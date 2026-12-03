package com.example.attendance.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.attendance.entity.AppUser;
import com.example.attendance.entity.BoardPost;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.exception.BusinessException.Type;
import com.example.attendance.repository.AppUserRepository;
import com.example.attendance.repository.BoardPostRepository;

@Service
public class BoardService {

    private final BoardPostRepository posts;
    private final AppUserRepository users;

    public BoardService(BoardPostRepository posts, AppUserRepository users) {
        this.posts = posts;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<BoardPost> list(Long departmentId) {
        return posts.findTop100ByDepartment_IdOrderByCreatedAtDesc(departmentId);
    }

    @Transactional
    public void create(Long userId, String body) {
        AppUser u = users.findById(userId).orElseThrow(() -> new BusinessException(Type.NOT_FOUND, "ユーザーが見つかりません"));
        BoardPost p = new BoardPost();
        p.department = u.department;
        p.user = u;
        p.body = body.trim();
        posts.save(p);
    }

    /** 投稿者本人または管理者のみ削除可。他部署の投稿は削除不可。 */
    @Transactional
    public void delete(Long postId, Long userId, Long departmentId, boolean admin) {
        BoardPost p = posts.findById(postId)
                .orElseThrow(() -> new BusinessException(Type.NOT_FOUND, "投稿が見つかりません"));
        boolean sameDept = p.department.id.equals(departmentId);
        boolean author = p.user.id.equals(userId);
        if (!sameDept || !(author || admin)) {
            throw new BusinessException(Type.FORBIDDEN, "この投稿を削除する権限がありません");
        }
        posts.delete(p);
    }
}
