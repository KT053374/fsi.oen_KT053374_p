package com.cerner.fsi.oen.config.dao;

import org.springframework.test.context.ContextConfiguration;

import com.cerner.fsi.oen.dao.test.BaseDaoTest;

@ContextConfiguration(locations = "/spring/internal/oen-config-dao-test.xml")
public abstract class BaseConfigDaoTest extends BaseDaoTest
{
}
