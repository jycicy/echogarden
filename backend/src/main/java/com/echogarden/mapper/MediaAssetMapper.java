package com.echogarden.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.echogarden.entity.MediaAsset;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MediaAssetMapper extends BaseMapper<MediaAsset> {

    /**
     * Count references to an uploaded image across all other tables/articles
     * before deleting it from media_asset and object storage (R2/local).
     * Uses STRPOS instead of LIKE so underscores/percent chars in keys cannot act as wildcards.
     */
    @Select("SELECT "
            + "(SELECT COUNT(*) FROM article WHERE id <> #{excludeArticleId} "
            + "  AND (cover_image = #{url} "
            + "       OR (#{fileKey} <> '' AND STRPOS(COALESCE(content_md, ''), #{fileKey}) > 0) "
            + "       OR (#{fileKey} <> '' AND STRPOS(COALESCE(content_json, ''), #{fileKey}) > 0))) "
            + "+ (SELECT COUNT(*) FROM acg_item WHERE cover_url = #{url} OR #{url} = ANY(gallery)) "
            + "+ (SELECT COUNT(*) FROM moment WHERE #{url} = ANY(images)) "
            + "+ (SELECT COUNT(*) FROM site_setting WHERE setting_value = #{url}) "
            + "+ (SELECT COUNT(*) FROM blog_user WHERE avatar_url = #{url})")
    long countExternalReferences(@Param("excludeArticleId") Long excludeArticleId,
                                 @Param("url") String url,
                                 @Param("fileKey") String fileKey);
}
