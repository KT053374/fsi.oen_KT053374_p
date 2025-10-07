package com.cerner.fsi.oen.plugin.template.cmop;

import com.cerner.fsi.oen.model.template.definition.TemplateException;
import com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate;

public class CancelCmopOutboundTemplate extends BaseXmlOenTemplate
{

    public static final String FILE_NAME = "oen-template-definition-cmop-query.xml";

    public CancelCmopOutboundTemplate() throws TemplateException
    {
    }

    /**
     * @see com.cerner.fsi.oen.schema.template.xml.BaseXmlOenTemplate#getXmlFileName()
     */
    @Override
    protected String getXmlFileName()
    {
        return FILE_NAME;
    }
}