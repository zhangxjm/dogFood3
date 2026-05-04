package com.music.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.Parent;
import com.music.mapper.ParentMapper;
import com.music.service.ParentService;
import org.springframework.stereotype.Service;

@Service
public class ParentServiceImpl extends ServiceImpl<ParentMapper, Parent> implements ParentService {
}
