package org.lj.tails.service;
import org.lj.tails.pojo.PageResult;
import java.util.List;
import java.util.Map;

public interface LeaveService {
    void add(Map<String, Object> params);

    PageResult page(Integer page, Integer pageSize, String name, Integer clazzId);

    void audit(Map<String, Object> params);

    List<Map<String, Object>> getByStudentId(Integer studentId);
}
