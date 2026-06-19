package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.lj.tails.pojo.VideoAdminPageVO;
import org.lj.tails.pojo.VideoInfo;
import org.lj.tails.pojo.VideoStudentDetailVO;
import org.lj.tails.pojo.VideoStudentListVO;

import java.util.List;

@Mapper
public interface VideoInfoMapper {
    void insert(VideoInfo videoInfo);

    List<VideoAdminPageVO> pageAdmin(@Param("categoryId") Long categoryId);

    void logicDelete(@Param("id") Long id);

    int countActiveById(@Param("id") Long id);

    VideoAdminPageVO getAdminDetailById(@Param("id") Long id);

    List<VideoStudentListVO> pageStudent(@Param("categoryId") Long categoryId);

    VideoStudentDetailVO getStudentDetailById(@Param("id") Long id);
}
