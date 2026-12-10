package com.itheima.system.clazz.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.common.exception.BizException;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.DataScope;
import com.itheima.system.clazz.mapper.ClazzMapper;
import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.dto.ClazzPageQueryDTO;
import com.itheima.common.result.PageResult;
import com.itheima.system.clazz.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class ClazzServiceImpl implements ClazzService {
    @Autowired
    private ClazzMapper clazzMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public PageResult<Clazz> page(ClazzPageQueryDTO clazzPageQueryDTO) {
        // 老师只能看自己带的班；管理员/咨询师为 null，不限制
        clazzPageQueryDTO.setTeacherId(DataScope.teacherId());
        PageHelper.startPage(clazzPageQueryDTO.getPage(), clazzPageQueryDTO.getPageSize());
        Page<Clazz> clazzList = (Page<Clazz>) clazzMapper.list(clazzPageQueryDTO);
        clazzList.forEach(clazz -> calcStatus(clazz, LocalDateTime.now()));
        return new PageResult<>(clazzList.getTotal(), clazzList.getResult());
    }

    /**
     * {
     *   "name": "JavaEE就业166期",<br><br>
     *   "room": "101",<br><br>
     *   "beginDate": "2023-06-01",<br><br>
     *   "endDate": "2024-01-25",<br><br>
     *   "masterId": 7,<br><br>
     *   "subject": 1
     * }
     * @param clazz
     */
    @Override
    public void save(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.insert(clazz);
    }

    @Override
    public Clazz getInfo(Integer id) {
        Clazz clazzMapperById = clazzMapper.getByIdScoped(id, DataScope.teacherId());
        if (clazzMapperById == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "班级不存在或无权访问");
        }
        calcStatus(clazzMapperById, LocalDateTime.now());
        return clazzMapperById;
    }

    @Override
    public void update(Clazz clazz) {
        clazzMapper.update(clazz);
    }

    @Override
    public void delete(Integer id) {
        clazzMapper.delete(id);
    }

    @Override
    public List<Clazz> findAll() {
        return clazzMapper.findAll(DataScope.teacherId());
    }

    private void calcStatus(Clazz clazz, LocalDateTime nowTime) {
        if (nowTime.isBefore(clazz.getBeginDate().atStartOfDay())){
            clazz.setStatus("未开班");
            return;
        }
        if (nowTime.isAfter(clazz.getBeginDate().atStartOfDay()) && nowTime.isBefore(clazz.getEndDate().atStartOfDay())){
            clazz.setStatus("已开班");
            return;
        }
        if (nowTime.isAfter(clazz.getEndDate().atStartOfDay())){
            clazz.setStatus("已结课");
        }
    }
}
