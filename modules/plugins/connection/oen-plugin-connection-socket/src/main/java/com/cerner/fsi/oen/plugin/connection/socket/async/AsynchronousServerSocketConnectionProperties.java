//package com.cerner.fsi.oen.plugin.connection.socket.async;
//
//import com.cerner.fsi.oen.model.connection.AsynchronousConnectionProperties;
//import com.cerner.fsi.oen.plugin.connection.socket.ServerSocketConnectionProperties;
//import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
//
//public class AsynchronousServerSocketConnectionProperties extends ServerSocketConnectionProperties implements
//      AsynchronousConnectionProperties
//{
//   private static final long serialVersionUID = -1655202596055730658L;
//
//   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynch-socket.waitttime.display")
//   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynch-socket.waitttime.description")
//   @PropertyRequired(false)
//   private long waitTime;
//
//   public AsynchronousServerSocketConnectionProperties()
//   {
//   }
//
//   public AsynchronousServerSocketConnectionProperties(String localHostName, int localPort, boolean forceDisconnect,
//         long forceAfterTimeout, boolean continuous, int maxSessions, long waitTime, int receiveBufferSize, boolean reuseAddress,
//         int soTimeout, int sendBufferSize, int soLinger, boolean keepAlive, boolean sslEnabled, String keystore,
//         String keyPassword, String truststore, String trustPassword)
//   {
//      super(localHostName, localPort, forceDisconnect, forceAfterTimeout, continuous, maxSessions, receiveBufferSize, reuseAddress,
//            soTimeout, sendBufferSize, soLinger, keepAlive, sslEnabled, keystore, keyPassword, truststore, trustPassword);
//      this.waitTime = waitTime;
//   }
//
//   public long getWaitTime()
//   {
//      return waitTime;
//   }
//
//   public void setWaitTime(long waitTime)
//   {
//      this.waitTime = waitTime;
//   }
//}
