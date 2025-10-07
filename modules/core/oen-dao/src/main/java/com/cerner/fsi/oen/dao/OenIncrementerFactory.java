package com.cerner.fsi.oen.dao;


public interface OenIncrementerFactory
{
   Incrementer createIncrementer(String incrementerName);
}
