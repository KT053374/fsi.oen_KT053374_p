package com.cerner.fsi.oen.script.loader;

import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/internal/oen-script-file-test.xml")
public class FileScriptLoaderTest extends BaseScriptLoaderTest
{
}
