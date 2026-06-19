package org.lj.tails.service.Impl;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProvider;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.lj.tails.exception.BusinessException;
import org.lj.tails.mapper.VideoCategoryMapper;
import org.lj.tails.mapper.VideoInfoMapper;
import org.lj.tails.mapper.VideoStudyProgressMapper;
import org.lj.tails.pojo.OssVideoUploadSignature;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.VideoAdminPageVO;
import org.lj.tails.pojo.VideoAdminProgressRowVO;
import org.lj.tails.pojo.VideoAdminProgressSummaryVO;
import org.lj.tails.pojo.VideoCategory;
import org.lj.tails.pojo.VideoInfo;
import org.lj.tails.pojo.VideoInfoSaveRequest;
import org.lj.tails.pojo.VideoPageQuery;
import org.lj.tails.pojo.VideoProgressReportRequest;
import org.lj.tails.pojo.VideoStudentDetailVO;
import org.lj.tails.pojo.VideoStudentListVO;
import org.lj.tails.pojo.VideoStudyProgress;
import org.lj.tails.pojo.VideoUploadSignatureRequest;
import org.lj.tails.service.VideoService;
import org.lj.tails.utils.AliyunOSSProperties;
import org.lj.tails.utils.CurrentHolder;
import org.lj.tails.utils.VideoPermissionHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class VideoServiceImpl implements VideoService {
    private static final long MAX_VIDEO_SIZE = 2L * 1024 * 1024 * 1024;
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("mp4", "avi", "mov", "wmv");

    @Autowired
    private VideoCategoryMapper videoCategoryMapper;

    @Autowired
    private VideoInfoMapper videoInfoMapper;

    @Autowired
    private VideoStudyProgressMapper videoStudyProgressMapper;

    @Autowired
    private AliyunOSSProperties aliyunOSSProperties;

    @Autowired
    private VideoPermissionHelper videoPermissionHelper;

    @Override
    public List<VideoCategory> listAllCategoriesForAdmin() {
        videoPermissionHelper.checkTeacherAccess();
        return videoCategoryMapper.listAll();
    }

    @Override
    public List<VideoCategory> listEnabledCategoriesForStudent() {
        videoPermissionHelper.checkStudentAccess();
        return videoCategoryMapper.listEnabled();
    }

    @Override
    public OssVideoUploadSignature getUploadSignature(VideoUploadSignatureRequest request) {
        videoPermissionHelper.checkTeacherAccess();
        validateUploadRequest(request);
        String extension = getFileExtension(request.getFileName());
        String dir = buildDir();
        String objectKey = dir + UUID.randomUUID() + "." + extension;
        Date expiration = new Date(System.currentTimeMillis() + 5 * 60 * 1000);
        String contentType = getContentType(extension);

        OSS ossClient = buildOssClient();
        try {
            GeneratePresignedUrlRequest presignedRequest = new GeneratePresignedUrlRequest(
                    aliyunOSSProperties.getBucketName(),
                    objectKey,
                    HttpMethod.PUT
            );
            presignedRequest.setExpiration(expiration);
            presignedRequest.setContentType(contentType);

            URL signedUrl = ossClient.generatePresignedUrl(presignedRequest);

            OssVideoUploadSignature signature = new OssVideoUploadSignature();
            signature.setSignature(signedUrl.toString());
            signature.setHost(getBucketHost());
            signature.setKey(objectKey);
            signature.setExpire(String.valueOf(expiration.getTime()));
            signature.setDir(dir);
            signature.setMaxSize(MAX_VIDEO_SIZE);
            signature.setContentType(contentType);
            signature.setAccessKeyId(aliyunOSSProperties.getAccessKeyId());
            signature.setPolicy("");
            signature.setCallback("");
            return signature;
        } catch (Exception e) {
            throw new BusinessException("生成OSS上传签名失败: " + e.getMessage());
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public void saveVideoInfo(VideoInfoSaveRequest request) {
        videoPermissionHelper.checkTeacherAccess();
        validateSaveRequest(request);
        VideoInfo videoInfo = new VideoInfo();
        videoInfo.setVideoTitle(request.getVideoTitle());
        videoInfo.setCategoryId(request.getCategoryId());
        videoInfo.setVideoOssUrl(request.getVideoOssUrl());
        videoInfo.setCoverUrl(request.getCoverUrl());
        videoInfo.setVideoDuration(request.getVideoDuration());
        videoInfo.setFileSize(request.getFileSize());
        videoInfo.setUploadUserId(getCurrentUserId());
        videoInfo.setUploadTime(LocalDateTime.now());
        videoInfo.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        videoInfo.setDelFlag(0);
        videoInfoMapper.insert(videoInfo);
    }

    @Override
    public PageResult<VideoAdminPageVO> pageAdmin(VideoPageQuery query) {
        videoPermissionHelper.checkTeacherAccess();
        PageHelper.startPage(query.getPage(), query.getPageSize());
        Long categoryId = normalizeCategoryId(query.getCategoryId());
        Page<VideoAdminPageVO> page = (Page<VideoAdminPageVO>) videoInfoMapper.pageAdmin(categoryId);
        List<VideoAdminPageVO> rows = page.getResult();
        try {
            enrichAdminPageRows(rows);
        } catch (RuntimeException e) {
            if (!isStudyProgressTableMissing(e)) {
                throw e;
            }
            rows.forEach(this::clearAdminProgress);
        }
        return new PageResult<>(page.getTotal(), rows);
    }

    @Override
    public PageResult<VideoAdminProgressRowVO> pageAdminProgress(Long videoId, VideoPageQuery query) {
        videoPermissionHelper.checkTeacherAccess();
        validateVideoId(videoId);
        if (videoInfoMapper.countActiveById(videoId) == 0) {
            throw new BusinessException("视频不存在");
        }
        PageHelper.startPage(query.getPage(), query.getPageSize());
        try {
            Page<VideoAdminProgressRowVO> page = (Page<VideoAdminProgressRowVO>) videoStudyProgressMapper.pageAdminProgress(videoId);
            return new PageResult<>(page.getTotal(), page.getResult());
        } catch (RuntimeException e) {
            if (!isStudyProgressTableMissing(e)) {
                throw e;
            }
            return new PageResult<>(0L, List.of());
        }
    }

    @Override
    public void deleteVideo(Long id) {
        videoPermissionHelper.checkTeacherAccess();
        if (id == null || videoInfoMapper.countActiveById(id) == 0) {
            throw new BusinessException("视频不存在");
        }
        videoInfoMapper.logicDelete(id);
    }

    @Override
    public PageResult<VideoStudentListVO> pageStudent(VideoPageQuery query) {
        videoPermissionHelper.checkStudentAccess();
        if (query.getCategoryId() == null) {
            throw new BusinessException("分类ID不能为空");
        }
        if (videoCategoryMapper.countEnabledById(query.getCategoryId()) == 0) {
            throw new BusinessException("分类不存在或已禁用");
        }
        PageHelper.startPage(query.getPage(), query.getPageSize());
        Page<VideoStudentListVO> page = (Page<VideoStudentListVO>) videoInfoMapper.pageStudent(query.getCategoryId());
        List<VideoStudentListVO> rows = page.getResult();
        try {
            enrichStudentListRows(rows, getCurrentStudentId());
        } catch (RuntimeException e) {
            if (!isStudyProgressTableMissing(e)) {
                throw e;
            }
            rows.forEach(this::clearStudentProgress);
        }
        return new PageResult<>(page.getTotal(), rows);
    }

    @Override
    public VideoStudentDetailVO getStudentDetail(Long id) {
        videoPermissionHelper.checkStudentAccess();
        validateVideoId(id);
        VideoStudentDetailVO videoInfo = videoInfoMapper.getStudentDetailById(id);
        if (videoInfo == null) {
            throw new BusinessException("视频不存在或已下架");
        }
        try {
            applyStudentProgress(videoInfo, videoStudyProgressMapper.getByStudentAndVideo(getCurrentStudentId(), id));
        } catch (RuntimeException e) {
            if (!isStudyProgressTableMissing(e)) {
                throw e;
            }
            clearStudentProgress(videoInfo);
        }
        return videoInfo;
    }

    @Override
    public void reportStudyProgress(Long videoId, VideoProgressReportRequest request) {
        videoPermissionHelper.checkStudentAccess();
        validateVideoId(videoId);
        VideoStudentDetailVO videoInfo = videoInfoMapper.getStudentDetailById(videoId);
        if (videoInfo == null) {
            throw new BusinessException("视频不存在或已下架");
        }
        if (request == null) {
            throw new BusinessException("进度参数不能为空");
        }
        if (isStudyProgressTableUnavailable()) {
            throw new BusinessException("请先执行视频学习进度表初始化脚本后再使用学习进度功能");
        }

        long duration = normalizeDuration(request.getDurationSeconds(), videoInfo.getVideoDuration());
        if (Boolean.TRUE.equals(request.getResetProgress())) {
            VideoStudyProgress progress = new VideoStudyProgress();
            progress.setVideoId(videoId);
            progress.setStudentUserId(getCurrentStudentId());
            progress.setDurationSeconds(duration);
            progress.setLastStudyAt(LocalDateTime.now());
            videoStudyProgressMapper.resetByStudentAndVideo(progress);
            return;
        }
        long lastPosition = clampProgress(request.getLastPositionSeconds(), duration);
        long reportedMaxPosition = clampProgress(request.getMaxPositionSeconds(), duration);
        long maxPosition = Math.max(lastPosition, reportedMaxPosition);
        boolean completed = Boolean.TRUE.equals(request.getCompleted()) || (duration > 0 && maxPosition >= duration);

        VideoStudyProgress progress = new VideoStudyProgress();
        progress.setVideoId(videoId);
        progress.setStudentUserId(getCurrentStudentId());
        progress.setLastPositionSeconds(lastPosition);
        progress.setMaxPositionSeconds(completed ? duration : maxPosition);
        progress.setDurationSeconds(duration);
        progress.setCompleted(completed ? 1 : 0);
        progress.setCompletedAt(completed ? LocalDateTime.now() : null);
        progress.setLastStudyAt(LocalDateTime.now());
        videoStudyProgressMapper.upsert(progress);
    }

    private void enrichAdminPageRows(List<VideoAdminPageVO> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Long> videoIds = rows.stream().map(VideoAdminPageVO::getId).collect(Collectors.toList());
        List<VideoAdminProgressSummaryVO> summaryList = videoStudyProgressMapper.listAdminSummaryByVideoIds(videoIds);
        Map<Long, VideoAdminProgressSummaryVO> summaryMap = summaryList.stream()
                .collect(Collectors.toMap(VideoAdminProgressSummaryVO::getVideoId, Function.identity()));

        for (VideoAdminPageVO row : rows) {
            VideoAdminProgressSummaryVO summary = summaryMap.get(row.getId());
            if (summary == null) {
                clearAdminProgress(row);
                continue;
            }
            row.setLearnerCount(defaultLong(summary.getLearnerCount()));
            row.setStartedCount(defaultLong(summary.getStartedCount()));
            row.setCompletedCount(defaultLong(summary.getCompletedCount()));
            row.setAvgProgressPercent(summary.getAvgProgressPercent() == null ? BigDecimal.ZERO : summary.getAvgProgressPercent());
            row.setLastStudyAt(summary.getLastStudyAt());
        }
    }

    private void enrichStudentListRows(List<VideoStudentListVO> rows, Long studentId) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Long> videoIds = rows.stream().map(VideoStudentListVO::getId).collect(Collectors.toList());
        if (videoIds.isEmpty()) {
            return;
        }
        List<VideoStudyProgress> progressList = videoStudyProgressMapper.listByStudentAndVideoIds(studentId, videoIds);
        Map<Long, VideoStudyProgress> progressMap = progressList.stream()
                .collect(Collectors.toMap(VideoStudyProgress::getVideoId, Function.identity()));

        for (VideoStudentListVO row : rows) {
            applyStudentProgress(row, progressMap.get(row.getId()));
        }
    }

    private void applyStudentProgress(VideoStudentListVO row, VideoStudyProgress progress) {
        if (progress == null) {
            row.setLastPositionSeconds(0L);
            row.setMaxPositionSeconds(0L);
            row.setProgressPercent(0);
            row.setCompleted(false);
            row.setLastStudyAt(null);
            return;
        }
        long duration = normalizeDuration(progress.getDurationSeconds(), row.getVideoDuration());
        boolean completed = isCompleted(progress);
        long lastPosition = clampProgress(progress.getLastPositionSeconds(), duration);
        long maxPosition = completed ? duration : Math.max(lastPosition, clampProgress(progress.getMaxPositionSeconds(), duration));
        row.setLastPositionSeconds(lastPosition);
        row.setMaxPositionSeconds(maxPosition);
        row.setProgressPercent(computeProgressPercent(maxPosition, duration, completed));
        row.setCompleted(completed);
        row.setLastStudyAt(progress.getLastStudyAt());
    }

    private void applyStudentProgress(VideoStudentDetailVO row, VideoStudyProgress progress) {
        if (progress == null) {
            row.setLastPositionSeconds(0L);
            row.setMaxPositionSeconds(0L);
            row.setProgressPercent(0);
            row.setCompleted(false);
            row.setLastStudyAt(null);
            return;
        }
        long duration = normalizeDuration(progress.getDurationSeconds(), row.getVideoDuration());
        boolean completed = isCompleted(progress);
        long lastPosition = clampProgress(progress.getLastPositionSeconds(), duration);
        long maxPosition = completed ? duration : Math.max(lastPosition, clampProgress(progress.getMaxPositionSeconds(), duration));
        row.setLastPositionSeconds(lastPosition);
        row.setMaxPositionSeconds(maxPosition);
        row.setProgressPercent(computeProgressPercent(maxPosition, duration, completed));
        row.setCompleted(completed);
        row.setLastStudyAt(progress.getLastStudyAt());
    }

    private void clearAdminProgress(VideoAdminPageVO row) {
        row.setLearnerCount(0L);
        row.setStartedCount(0L);
        row.setCompletedCount(0L);
        row.setAvgProgressPercent(BigDecimal.ZERO);
        row.setLastStudyAt(null);
    }

    private void clearStudentProgress(VideoStudentListVO row) {
        row.setLastPositionSeconds(0L);
        row.setMaxPositionSeconds(0L);
        row.setProgressPercent(0);
        row.setCompleted(false);
        row.setLastStudyAt(null);
    }

    private void clearStudentProgress(VideoStudentDetailVO row) {
        row.setLastPositionSeconds(0L);
        row.setMaxPositionSeconds(0L);
        row.setProgressPercent(0);
        row.setCompleted(false);
        row.setLastStudyAt(null);
    }

    private boolean isStudyProgressTableUnavailable() {
        try {
            videoStudyProgressMapper.listAdminSummaryByVideoIds(List.of(-1L));
            return false;
        } catch (RuntimeException e) {
            if (isStudyProgressTableMissing(e)) {
                return true;
            }
            throw e;
        }
    }

    private boolean isStudyProgressTableMissing(Throwable error) {
        Throwable current = error;
        while (current != null) {
            String message = current.getMessage();
            if (message != null && message.contains("sys_video_study_progress") && message.contains("doesn't exist")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private boolean isCompleted(VideoStudyProgress progress) {
        return progress != null && Integer.valueOf(1).equals(progress.getCompleted());
    }

    private int computeProgressPercent(long watchedSeconds, long durationSeconds, boolean completed) {
        if (completed) {
            return 100;
        }
        if (watchedSeconds <= 0 || durationSeconds <= 0) {
            return 0;
        }
        return (int) Math.min(99, Math.round(watchedSeconds * 100.0 / durationSeconds));
    }

    private long normalizeDuration(Long durationSeconds, Long fallbackDuration) {
        long duration = Math.max(defaultLong(durationSeconds), defaultLong(fallbackDuration));
        return Math.max(duration, 0L);
    }

    private long clampProgress(Long value, long duration) {
        long progress = Math.max(defaultLong(value), 0L);
        if (duration <= 0) {
            return progress;
        }
        return Math.min(progress, duration);
    }

    private long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private void validateVideoId(Long videoId) {
        if (videoId == null || videoId <= 0) {
            throw new BusinessException("视频ID不能为空");
        }
    }

    private void validateUploadRequest(VideoUploadSignatureRequest request) {
        if (request == null || request.getFileName() == null || request.getFileName().isBlank()) {
            throw new BusinessException("文件名不能为空");
        }
        if (request.getFileSize() == null || request.getFileSize() <= 0) {
            throw new BusinessException("文件大小不合法");
        }
        if (request.getFileSize() > MAX_VIDEO_SIZE) {
            throw new BusinessException("上传文件不能超过2GB");
        }
        String extension = getFileExtension(request.getFileName());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持mp4、avi、mov、wmv格式视频上传");
        }
    }

    private void validateSaveRequest(VideoInfoSaveRequest request) {
        if (request == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (request.getVideoTitle() == null || request.getVideoTitle().isBlank()) {
            throw new BusinessException("视频标题不能为空");
        }
        if (request.getCategoryId() == null) {
            throw new BusinessException("分类ID不能为空");
        }
        if (videoCategoryMapper.countById(request.getCategoryId()) == 0) {
            throw new BusinessException("分类不存在");
        }
        if (request.getVideoOssUrl() == null || request.getVideoOssUrl().isBlank()) {
            throw new BusinessException("视频播放地址不能为空");
        }
        if (request.getVideoDuration() == null || request.getVideoDuration() < 0) {
            throw new BusinessException("视频时长不合法");
        }
        if (request.getFileSize() == null || request.getFileSize() <= 0) {
            throw new BusinessException("文件大小不合法");
        }
        if (request.getFileSize() > MAX_VIDEO_SIZE) {
            throw new BusinessException("上传文件不能超过2GB");
        }
    }

    private String getFileExtension(String fileName) {
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            throw new BusinessException("文件格式不正确");
        }
        return fileName.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    private String getContentType(String extension) {
        switch (extension) {
            case "mp4":
                return "video/mp4";
            case "avi":
                return "video/x-msvideo";
            case "mov":
                return "video/quicktime";
            case "wmv":
                return "video/x-ms-wmv";
            default:
                return "application/octet-stream";
        }
    }

    private String buildDir() {
        return "video-station/" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "/";
    }

    private Long getCurrentUserId() {
        Integer currentId = CurrentHolder.getCurrentId();
        if (currentId == null) {
            throw new BusinessException("未获取到当前登录用户");
        }
        return currentId.longValue();
    }

    private Long getCurrentStudentId() {
        Integer currentId = CurrentHolder.getCurrentId();
        if (currentId == null) {
            throw new BusinessException("未获取到当前学员信息");
        }
        return currentId.longValue();
    }

    private Long normalizeCategoryId(Long categoryId) {
        if (categoryId == null || categoryId <= 0) {
            return null;
        }
        return categoryId;
    }

    private OSS buildOssClient() {
        CredentialsProvider credentialsProvider = new DefaultCredentialProvider(
                aliyunOSSProperties.getAccessKeyId(),
                aliyunOSSProperties.getAccessKeySecret()
        );
        ClientBuilderConfiguration configuration = new ClientBuilderConfiguration();
        configuration.setSignatureVersion(SignVersion.V4);
        return OSSClientBuilder.create()
                .endpoint(aliyunOSSProperties.getEndpoint())
                .credentialsProvider(credentialsProvider)
                .clientConfiguration(configuration)
                .region(aliyunOSSProperties.getRegion())
                .build();
    }

    private String getBucketHost() {
        String endpoint = aliyunOSSProperties.getEndpoint();
        return endpoint.split("//")[0] + "//" + aliyunOSSProperties.getBucketName() + "." + endpoint.split("//")[1];
    }
}
