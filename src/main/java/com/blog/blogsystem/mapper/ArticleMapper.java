package com.blog.blogsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blog.blogsystem.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
