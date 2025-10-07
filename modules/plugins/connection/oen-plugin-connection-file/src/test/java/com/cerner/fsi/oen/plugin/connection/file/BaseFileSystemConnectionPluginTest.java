package com.cerner.fsi.oen.plugin.connection.file;

import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.model.connection.BaseSimpleSourceEndpointConnectionAdapterTest;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-connection-file-test.xml")
@Transactional
public abstract class BaseFileSystemConnectionPluginTest extends BaseSimpleSourceEndpointConnectionAdapterTest
{
}
