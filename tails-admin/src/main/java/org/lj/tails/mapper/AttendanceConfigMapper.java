package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.lj.tails.pojo.AttendanceConfig;

@Mapper
public interface AttendanceConfigMapper {

    @Select("select * from attendance_config limit 1")
    AttendanceConfig getConfig();

    @Update("update attendance_config set work_start_time = #{workStartTime}, work_end_time = #{workEndTime}, " +
            "sign_mode = #{signMode}, location_name = #{locationName}, location_address = #{locationAddress}, " +
            "longitude = #{longitude}, latitude = #{latitude}, allowed_radius = #{allowedRadius}, " +
            "map_provider = #{mapProvider} where id = #{id}")
    void update(AttendanceConfig config);

    @Insert("insert into attendance_config(work_start_time, work_end_time, sign_mode, location_name, " +
            "location_address, longitude, latitude, allowed_radius, map_provider) " +
            "values(#{workStartTime}, #{workEndTime}, #{signMode}, #{locationName}, #{locationAddress}, " +
            "#{longitude}, #{latitude}, #{allowedRadius}, #{mapProvider})")
    void insert(AttendanceConfig config);
}
