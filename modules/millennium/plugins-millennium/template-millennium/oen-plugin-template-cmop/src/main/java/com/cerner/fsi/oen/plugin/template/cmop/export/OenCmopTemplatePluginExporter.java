package com.cerner.fsi.oen.plugin.template.cmop.export;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

import java.net.URI;
import java.net.URISyntaxException;

public class OenCmopTemplatePluginExporter extends BaseOenModelPluginExporter
{
    protected URI getPluginsUri() throws URISyntaxException
    {
        return new URI("urn:cerner:fsi:oen:plugin:template:cmop");
    }
}