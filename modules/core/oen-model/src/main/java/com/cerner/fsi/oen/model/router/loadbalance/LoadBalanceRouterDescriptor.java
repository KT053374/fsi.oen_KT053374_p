package com.cerner.fsi.oen.model.router.loadbalance;

interface LoadBalanceRouterDescriptor
{
   String getSegmentName();

   int getFieldNumber();

   int getFieldComponent();

   int getFieldSubcomponent();
}
