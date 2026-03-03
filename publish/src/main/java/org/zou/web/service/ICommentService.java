package org.zou.web.service;

import org.zou.dto.CommentDto;
import org.zou.vo.CommentVo;
import org.zou.web.model.Comment;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-06
 */
public interface ICommentService extends IService<Comment> {

    CommentVo addComment(CommentDto commentDto);

}
