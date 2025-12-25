package com.example.musicrecommend.mapper;

import com.example.musicrecommend.entity.Consumer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
@Mapper
public interface ConsumerMapper {
    int insert(Consumer record);

    int insertSelective(Consumer record);

    int updateByPrimaryKey(Consumer record);

    int verifyPassword(@Param("username") String username, @Param("password") String password);

    int existUsername(String username);

    int updateUserMsg(Consumer record);

    int updateUserAvator(Consumer record);

    int deleteUser(Integer id);

    List<Consumer> allUser();

    List<Consumer> userOfId(Integer id);

    List<Consumer> loginStatus(String username);
}
