package com.example.musicrecommend.controller;

import com.example.musicrecommend.dto.CommentDTO;
import com.example.musicrecommend.entity.Comment;
import com.example.musicrecommend.pojo.Result;
import com.example.musicrecommend.service.Impl.CommentServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/comment")
public class CommentController {

    private final CommentServiceImpl commentService;

    @PostMapping(value = "/add")
    public Result<Void> addComment(CommentDTO commentDTO){
        Comment comment = new Comment();
        comment.setUserId(commentDTO.getUserId());
        comment.setType(commentDTO.getType());

        if(commentDTO.getType() == 0){
            comment.setSongId(commentDTO.getSongId());
        }
        else if(commentDTO.getType() == 1){
            comment.setSongListId(commentDTO.getSongListId());
        }
        comment.setContent(commentDTO.getContent());
        comment.setCreateTime(new Date());
        boolean res = commentService.addComment(comment);
        if (res) {
            return Result.success(1,"添加成功", null);
        }
        else{
            return Result.error(0,"添加失败");
        }
    }

    //    获得指定歌曲ID的评论列表
    @GetMapping(value = "/song/detail")
    public Result<List<Comment>> commentOfSongId(CommentDTO commentDTO){
        List<Comment> res = commentService.commentOfSongId(commentDTO.getSongId());
        return Result.success( 1,"获取成功",res);
    }

    //    获得指定歌单ID的评论列表
    @GetMapping(value = "/songList/detail")
    public Result<List<Comment>> commentOfSongListId(CommentDTO commentDTO){
        List<Comment> res = commentService.commentOfSongListId(commentDTO.getSongListId());
        return Result.success(1,"获取成功",res);
    }

    //    点赞
    @PostMapping(value = "/like")
    public Object commentOfLike(CommentDTO commentDTO){
        Comment comment = new Comment();
        comment.setId(commentDTO.getId());
        comment.setUp(commentDTO.getUp());
        boolean res = commentService.updateCommentMsg(comment);
        if (res){
            return Result.success(1,"点赞成功", null);
        }
        else{
            return Result.error(0,"点赞失败");
        }
    }

    //    删除评论
    @GetMapping(value = "/delete")
    public Result<Boolean> deleteComment(CommentDTO commentDTO){
        boolean res = commentService.deleteComment(commentDTO.getId());
        if (res){
            return Result.success(1,"删除成功", null);
        }
        else{
            return Result.error(0,"删除失败");
        }
    }

    //    更新评论
    @PostMapping(value = "/update")
    public Result<Boolean> updateCommentMsg(CommentDTO commentDTO){
        Comment comment = new Comment();

        comment.setId(commentDTO.getId());
        comment.setUserId(commentDTO.getUserId());
        if (commentDTO.getSongId() == null) {
            comment.setSongId(null);
        }
        else{
            comment.setSongId(commentDTO.getSongId());
        }
        if(commentDTO.getSongListId() == null){
            comment.setSongListId(null);
        }
        else{
            comment.setSongListId(commentDTO.getSongListId());
        }
        comment.setContent(commentDTO.getContent());
        comment.setType(commentDTO.getType());
        comment.setUp(commentDTO.getUp());

        boolean res = commentService.updateCommentMsg(comment);
        if (res){
            return Result.success(1,"修改成功", null);
        }
        else{
            return Result.error(0,"修改失败");
        }
    }
}
