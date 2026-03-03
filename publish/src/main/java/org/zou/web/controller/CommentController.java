package org.zou.web.controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import org.springframework.stereotype.Controller;
import org.zou.dto.CommentDto;
import org.zou.dto.UserDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.util.JwtUtil;
import org.zou.vo.CommentVo;
import org.zou.web.service.ICommentService;

/**
 * <p>
 *  评论
 * </p>
 *
 * @author zou
 * @since 2026-02-06
 */
@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {

    private final ICommentService iCommentService;

    private final JwtUtil jwtUtil;

    /**
     *  添加评论成功并返回列表
     * @param commentDto
     * @return
     */
    @PostMapping("/addComment")
    public AjaxResult addComment(@RequestBody CommentDto commentDto , HttpServletRequest request ){
        UserDto user = jwtUtil.getUser(request);
        commentDto.setUserId(user.getId());
        CommentVo commentVo = iCommentService.addComment(commentDto);
        return AjaxResult.success(commentVo,"添加评论成功并返回列表");
    }



}
