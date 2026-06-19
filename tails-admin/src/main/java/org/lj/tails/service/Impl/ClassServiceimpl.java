package org.lj.tails.service.Impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.lj.tails.mapper.ClassMapper;
import org.lj.tails.pojo.Clazz;
import org.lj.tails.pojo.ClazzQueryParam;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.service.ClassService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClassServiceimpl implements ClassService {
   @Autowired
   private ClassMapper classMapper;

    @Override
    public PageResult<Clazz> getClassInfo(ClazzQueryParam clazzQueryParam) {
        //设置分页参数
        PageHelper.startPage(clazzQueryParam.getPage(), clazzQueryParam.getPageSize());
        
        //执行查询
        Page<Clazz> clazzPage = (Page<Clazz>) classMapper.getInfo(clazzQueryParam);
        
        // 设置班级状态
        List<Clazz> clazzList = clazzPage.getResult();
        for (Clazz clazz : clazzList) {
            setStatus(clazz);
        }
        
        //封装PageResult
        return new PageResult<>(clazzPage.getTotal(), clazzPage.getResult());
    }

    @Transactional
    @Override
    public void ClassDelete(Integer id) {
        classMapper.classDelete(id);
    }

    @Override
    public void classInson(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
       classMapper.classInson(clazz);
    }

    @Override
    public Clazz getInfo(Integer id) {
        Clazz clazz = classMapper.getinfo(id);
        setStatus(clazz);
        return clazz;
    }

    @Override
    public void updateClass(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
        classMapper.updateClass(clazz);

    }
    
    @Override
    public List<Clazz> getAllClasses() {
        return classMapper.getAllClasses();
    }

    @Override
    public long count() {
        return classMapper.count();
    }

    /**
     * 根据开课时间和结课时间设置班级状态
     * @param clazz 班级对象
     */
    private void setStatus(Clazz clazz) {
        if (clazz.getBeginDate() == null || clazz.getEndDate() == null) {
            clazz.setStatus("未知");
            return;
        }
        
        LocalDate now = LocalDate.now();
        if (now.isAfter(clazz.getEndDate())) {
            clazz.setStatus("已结课");
        } else if (now.isBefore(clazz.getBeginDate())) {
            clazz.setStatus("未开班");
        } else {
            clazz.setStatus("在读中");
        }
    }

}