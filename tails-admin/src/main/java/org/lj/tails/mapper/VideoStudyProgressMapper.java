package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.lj.tails.pojo.VideoAdminProgressRowVO;
import org.lj.tails.pojo.VideoAdminProgressSummaryVO;
import org.lj.tails.pojo.VideoStudyProgress;

import java.util.List;

@Mapper
public interface VideoStudyProgressMapper {
    void upsert(VideoStudyProgress progress);

    void resetByStudentAndVideo(VideoStudyProgress progress);

    VideoStudyProgress getByStudentAndVideo(@Param("studentUserId") Long studentUserId, @Param("videoId") Long videoId);

    List<VideoStudyProgress> listByStudentAndVideoIds(@Param("studentUserId") Long studentUserId, @Param("videoIds") List<Long> videoIds);

    List<VideoAdminProgressSummaryVO> listAdminSummaryByVideoIds(@Param("videoIds") List<Long> videoIds);

    List<VideoAdminProgressRowVO> pageAdminProgress(@Param("videoId") Long videoId);
}
