package com.cerner.fsi.oen.millennium.msgview;

public interface MsgviewInvocationHook
{
   void writeEx(int handle, int commit, String user, String location, String source, String sourceref, String event, int level,
         String data);
}
