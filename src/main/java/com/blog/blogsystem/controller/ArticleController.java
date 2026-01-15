package com.blog.blogsystem.controller;

import com.blog.blogsystem.entity.Article;
import com.blog.blogsystem.service.ArticleService;
import com.blog.blogsystem.util.JwtUtil;
import com.blog.blogsystem.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private JwtUtil jwtUtil;

    // 从token中解析用户ID（封装成工具方法）
    private Integer getUserId(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            return null;
        }
        return jwtUtil.getUserIdFromToken(token);
    }

    // 新增文章接口（POST请求，支持Params传参）
    @PostMapping("/add")
    public Result<?> addArticle(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam String category,
            @RequestParam Integer userId,
            HttpServletRequest request) {
        // 1. 校验token中的用户ID和传参的userId是否一致（防止越权）
        Integer loginUserId = getUserId(request);
        if (loginUserId == null || !loginUserId.equals(userId)) {
            return Result.error("登录状态失效或无权新增文章");
        }
        // 2. 封装文章对象
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setCategory(category);
        article.setUserId(userId);
        // 3. 保存文章
        articleService.save(article);
        return Result.success("文章新增成功");
    }

    // 查询所有文章接口（GET请求）
    @GetMapping("/list")
    public Result<?> listArticles() {
        List<Article> articleList = articleService.list();
        return Result.success(articleList);
    }

    // 根据ID查询文章接口（GET请求）
    @GetMapping("/{id}")
    public Result<?> getArticleById(@PathVariable Integer id) {
        Article article = articleService.getById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }
        return Result.success(article);
    }

    // 修改文章接口（PUT请求，支持JSON传参）
    @PutMapping("/update")
    public Result<?> updateArticle(@RequestBody Article article, HttpServletRequest request) {
        // 1. 校验文章是否存在
        Article oldArticle = articleService.getById(article.getId());
        if (oldArticle == null) {
            return Result.error("文章不存在");
        }
        // 2. 校验权限
        Integer loginUserId = getUserId(request);
        if (!oldArticle.getUserId().equals(loginUserId)) {
            return Result.error("无权修改他人文章");
        }
        // 3. 更新文章
        articleService.updateById(article);
        return Result.success("文章修改成功");
    }

    // 删除文章接口（DELETE请求）
    @DeleteMapping("/{id}")
    public Result<?> deleteArticle(@PathVariable Integer id, HttpServletRequest request) {
        // 1. 校验文章是否存在
        Article article = articleService.getById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }
        // 2. 校验权限
        Integer loginUserId = getUserId(request);
        if (!article.getUserId().equals(loginUserId)) {
            return Result.error("无权删除他人文章");
        }
        // 3. 删除文章
        articleService.removeById(id);
        return Result.success("文章删除成功");
    }
}