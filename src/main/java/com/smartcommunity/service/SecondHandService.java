package com.smartcommunity.service;

import com.smartcommunity.model.SecondHand;

import java.sql.SQLException;
import java.util.List;

/**
 * 二手市场服务接口
 */
public interface SecondHandService {

    /**
     * 发布二手物品
     * @param item 二手物品对象
     * @return 物品ID
     * @throws SQLException SQLException
     */
    Long publishItem(SecondHand item) throws SQLException;

    /**
     * 更新二手物品信息
     * @param item 二手物品对象
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateItem(SecondHand item) throws SQLException;

    /**
     * 删除二手物品
     * @param itemId 物品ID
     * @param userId 用户ID
     * @return 是否删除成功
     * @throws SQLException SQLException
     */
    boolean deleteItem(Long itemId, Long userId) throws SQLException;

    /**
     * 根据ID获取二手物品详情
     * @param itemId 物品ID
     * @return 二手物品对象
     * @throws SQLException SQLException
     */
    SecondHand getItemById(Long itemId) throws SQLException;

    /**
     * 根据条件查询二手物品列表
     * @param category 分类（可选）
     * @param minPrice 最低价格（可选）
     * @param maxPrice 最高价格（可选）
     * @param status 状态（可选，0:在售,1:已售出）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 二手物品列表
     * @throws SQLException SQLException
     */
    List<SecondHand> getItemsByCondition(String category, Double minPrice, Double maxPrice, Integer status, int pageNum, int pageSize) throws SQLException;

    /**
     * 更新二手物品状态（如标记为已售出）
     * @param itemId 物品ID
     * @param userId 用户ID
     * @param status 新状态
     * @return 是否更新成功
     * @throws SQLException SQLException
     */
    boolean updateItemStatus(Long itemId, Long userId, int status) throws SQLException;
}