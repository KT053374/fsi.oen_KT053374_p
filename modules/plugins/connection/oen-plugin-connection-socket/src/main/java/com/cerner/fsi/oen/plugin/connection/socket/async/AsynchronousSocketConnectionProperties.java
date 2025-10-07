//package com.cerner.fsi.oen.plugin.connection.socket.async;
//
//import com.cerner.fsi.oen.model.connection.AsynchronousConnectionProperties;
//import com.cerner.fsi.oen.plugin.connection.socket.SocketConnectionProperties;
//import com.cerner.fsi.oen.plugin.connection.socket.i18n.OenSocketConnI18n;
//
//public class AsynchronousSocketConnectionProperties extends SocketConnectionProperties implements AsynchronousConnectionProperties
//{
//   private static final long serialVersionUID = 5728039358373746273L;
//
//   @PropertyDisplay(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynch-socket.waitttime.display")
//   @PropertyDescription(i18nClass = OenSocketConnI18n.class, i18nKey = "oen.connection.properties.asynch-socket.waitttime.description")
//   @PropertyRequired(false)
//   private long waitTime;
//
//   public AsynchronousSocketConnectionProperties()
//   {
//   }
//
//   public AsynchronousSocketConnectionProperties(String localHostName, int localPort, String remoteHostName, int remotePort,
//         boolean forceDisconnect, long forceAfterTimeout, boolean continuous, int maxSessions, long waitTime,
//         int receiveBufferSize, boolean reuseAddress, int soTimeout, int sendBufferSize, int soLinger, boolean keepAlive,
//         boolean sslEnabled, String keystore, String keyPassword, String truststore, String trustPassword)
//   {
//      super(localHostName, localPort, remoteHostName, remotePort, forceDisconnect, forceAfterTimeout, continuous,
//            receiveBufferSize, reuseAddress, soTimeout, sendBufferSize, soLinger, keepAlive, sslEnabled, keystore, keyPassword,
//            truststore, trustPassword);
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
