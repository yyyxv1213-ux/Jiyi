package com.jiyi.modules.user;

import com.jiyi.common.BizException;
import com.jiyi.common.ErrorCode;
import com.jiyi.entity.SysUser;
import com.jiyi.mapper.SysUserMapper;
import com.jiyi.modules.user.dto.ProfileRequest;
import com.jiyi.modules.user.dto.ProfileVO;
import com.jiyi.security.SecurityUtils;
import org.springframework.stereotype.Service;

/**
 * 个人资料读写。
 */
@Service
public class UserService {

    private final SysUserMapper userMapper;

    public UserService(SysUserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public ProfileVO getProfile() {
        SysUser user = requireCurrentUser();
        ProfileVO vo = new ProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setSignature(user.getSignature());
        vo.setMotto(user.getMotto());
        vo.setTotalGrowth(user.getTotalGrowth());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    public void updateProfile(ProfileRequest request) {
        SysUser user = requireCurrentUser();
        user.setNickname(request.getNickname().trim());
        user.setAvatar(request.getAvatar());
        user.setSignature(request.getSignature());
        user.setMotto(request.getMotto());
        userMapper.updateById(user);
    }

    /**
     * 当前用户一定是从 token 里来的，正常不会查不到。
     * 真查不到说明库被清过而 token 还在，按未登录处理。
     */
    private SysUser requireCurrentUser() {
        SysUser user = userMapper.selectById(SecurityUtils.userId());
        if (user == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return user;
    }
}
