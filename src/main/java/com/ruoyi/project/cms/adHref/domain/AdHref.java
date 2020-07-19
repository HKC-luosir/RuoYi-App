package com.ruoyi.project.cms.adHref.domain;

import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 广告表 cms_ad_href
 * 
 * @author shiling_deng
 * @date 2019-08-02
 */
public class AdHref extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/** ID */
	private String id;
	/** 图片 */
	private String pic;
	/** 名称 */
	private String name;
	/** 链接 */
	private String href;
	/** 目标 */
	private String target;
	/** 排序 */
	private Integer sort;
	/** 类型 */
	private String type;
	/**  */
	private String remarks;

	public void setId(String id) 
	{
		this.id = id;
	}

	public String getId() 
	{
		return id;
	}
	public void setPic(String pic) 
	{
		this.pic = pic;
	}

	public String getPic() 
	{
		return pic;
	}
	public void setName(String name) 
	{
		this.name = name;
	}

	public String getName() 
	{
		return name;
	}
	public void setHref(String href) 
	{
		this.href = href;
	}

	public String getHref() 
	{
		return href;
	}
	public void setTarget(String target) 
	{
		this.target = target;
	}

	public String getTarget() 
	{
		return target;
	}
	public void setSort(Integer sort) 
	{
		this.sort = sort;
	}

	public Integer getSort() 
	{
		return sort;
	}
	public void setType(String type) 
	{
		this.type = type;
	}

	public String getType() 
	{
		return type;
	}
	public void setRemarks(String remarks) 
	{
		this.remarks = remarks;
	}

	public String getRemarks() 
	{
		return remarks;
	}

    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("pic", getPic())
            .append("name", getName())
            .append("href", getHref())
            .append("target", getTarget())
            .append("sort", getSort())
            .append("type", getType())
            .append("remarks", getRemarks())
            .toString();
    }
}
