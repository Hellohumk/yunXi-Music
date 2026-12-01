package com.music.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.entity.RankList;
import com.music.mapper.RankListMapper;
import com.music.service.IRankListService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RankListServiceImpl extends ServiceImpl<RankListMapper, RankList> implements IRankListService {
}
