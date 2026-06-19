package org.lj.tails.service;

import org.lj.tails.pojo.OssVideoUploadSignature;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.VideoAdminPageVO;
import org.lj.tails.pojo.VideoAdminProgressRowVO;
import org.lj.tails.pojo.VideoCategory;
import org.lj.tails.pojo.VideoInfoSaveRequest;
import org.lj.tails.pojo.VideoPageQuery;
import org.lj.tails.pojo.VideoProgressReportRequest;
import org.lj.tails.pojo.VideoStudentDetailVO;
import org.lj.tails.pojo.VideoStudentListVO;
import org.lj.tails.pojo.VideoUploadSignatureRequest;

import java.util.List;

public interface VideoService {
    List<VideoCategory> listAllCategoriesForAdmin();

    List<VideoCategory> listEnabledCategoriesForStudent();

    OssVideoUploadSignature getUploadSignature(VideoUploadSignatureRequest request);

    void saveVideoInfo(VideoInfoSaveRequest request);

    PageResult<VideoAdminPageVO> pageAdmin(VideoPageQuery query);

    PageResult<VideoAdminProgressRowVO> pageAdminProgress(Long videoId, VideoPageQuery query);

    void deleteVideo(Long id);

    PageResult<VideoStudentListVO> pageStudent(VideoPageQuery query);

    VideoStudentDetailVO getStudentDetail(Long id);

    void reportStudyProgress(Long videoId, VideoProgressReportRequest request);
}
