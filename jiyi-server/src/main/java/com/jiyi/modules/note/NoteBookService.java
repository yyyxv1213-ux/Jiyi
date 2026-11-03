package com.jiyi.modules.note;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.entity.Note;
import com.jiyi.entity.NoteBook;
import com.jiyi.mapper.NoteBookMapper;
import com.jiyi.mapper.NoteMapper;
import com.jiyi.modules.note.dto.NoteBookRequest;
import com.jiyi.modules.note.dto.NoteBookVO;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 笔记本。
 * 删笔记本的时候不连笔记一起删，把笔记挪到"未分类"，这行为用户比较能接受。
 */
@Service
public class NoteBookService {

    private final NoteBookMapper noteBookMapper;
    private final NoteMapper noteMapper;

    public NoteBookService(NoteBookMapper noteBookMapper, NoteMapper noteMapper) {
        this.noteBookMapper = noteBookMapper;
        this.noteMapper = noteMapper;
    }

    public List<NoteBookVO> list() {
        Long uid = SecurityUtils.userId();
        List<NoteBook> books = noteBookMapper.selectList(new LambdaQueryWrapper<NoteBook>()
                .eq(NoteBook::getUserId, uid)
                .orderByAsc(NoteBook::getSortNo)
                .orderByAsc(NoteBook::getId));

        List<NoteBookVO> result = new ArrayList<>(books.size());
        for (NoteBook book : books) {
            NoteBookVO vo = new NoteBookVO();
            vo.setId(book.getId());
            vo.setName(book.getName());
            vo.setSortNo(book.getSortNo());
            // 笔记本数量一般就几个，循环里查一次计数不算过分
            Long count = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                    .eq(Note::getUserId, uid)
                    .eq(Note::getNotebookId, book.getId()));
            vo.setNoteCount(count == null ? 0 : count.intValue());
            result.add(vo);
        }
        return result;
    }

    public Long create(NoteBookRequest request) {
        NoteBook book = new NoteBook();
        book.setUserId(SecurityUtils.userId());
        book.setName(request.getName().trim());
        book.setSortNo(request.getSortNo() == null ? 0 : request.getSortNo());
        book.setDeleted(0);
        noteBookMapper.insert(book);
        return book.getId();
    }

    public void update(Long id, NoteBookRequest request) {
        NoteBook book = requireOwn(id);
        book.setName(request.getName().trim());
        if (request.getSortNo() != null) {
            book.setSortNo(request.getSortNo());
        }
        noteBookMapper.updateById(book);
    }

    @Transactional
    public void delete(Long id) {
        requireOwn(id);
        // 先把挂在这本书下的笔记解绑
        noteMapper.update(null, new LambdaUpdateWrapper<Note>()
                .eq(Note::getNotebookId, id)
                .eq(Note::getUserId, SecurityUtils.userId())
                .set(Note::getNotebookId, null));
        noteBookMapper.deleteById(id);
    }

    private NoteBook requireOwn(Long id) {
        NoteBook book = noteBookMapper.selectById(id);
        if (book == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!book.getUserId().equals(SecurityUtils.userId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        return book;
    }
}
