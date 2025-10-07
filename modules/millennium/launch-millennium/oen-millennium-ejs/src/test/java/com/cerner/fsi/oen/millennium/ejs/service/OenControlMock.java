//package com.cerner.fsi.oen.millennium.ejs.service;
//
//import java.net.UnknownHostException;
//
//import com.cerner.system.enterprise.server.Server;
//import com.cerner.system.enterprise.server.ServerException;
//import com.cerner.system.enterprise.server.ServerReply;
//import com.cerner.system.enterprise.server.ServerRequest;
//
///**
// * <p>
// * <i>OenControlServiceMock</i> is an Enterprise Server implementation for the
// * OenControlServiceMock.
// * </p>
// * 
// * @author com.cerner.system.enterprise.tools.server.ServerGenerator (Revision: 53533)
// */
//public class OenControlMock extends Server
//{
//
//   OenControl controlService = new OenControl();
//   /**
//    * <p>
//    * Handler for the OenGetChannelInfo messages.
//    * </p>
//    * <p>
//    * Request -
//    * </p>
//    * 
//    * <pre>
//    * struct channelInfoRequest
//    * {
//    * }
//    * </pre>
//    * <p>
//    * Reply -
//    * </p>
//    * 
//    * <pre>
//    * struct channelInfoReply
//    * {
//    *     list (comserver) comservers;
//    * }
//    * </pre>
//    */
//   public void handleOenGetChannelInfo(ServerRequest request, ServerReply reply) throws ServerException
//   {
//      controlService.handleOenGetChannelInfo(request, reply);
//   }
//
//   /**
//    * <p>
//    * Handler for the OenGetChannelStats messages.
//    * </p>
//    * <p>
//    * Request -
//    * </p>
//    * 
//    * <pre>
//    * struct statsRequest
//    * {
//    * }
//    * </pre>
//    * <p>
//    * Reply -
//    * </p>
//    * 
//    * <pre>
//    * struct statsReply
//    * {
//    *     list (comchannel_stats) comchannels;
//    * }
//    * </pre>
//    */
//   public void handleOenGetChannelStats(ServerRequest request, ServerReply reply) throws ServerException
//   {
//      controlService.handleOenGetChannelStats(request, reply);
//   }
//
//   /**
//    * <p>
//    * Handler for the OenGetControlUri messages.
//    * </p>
//    * <p>
//    * Request -
//    * </p>
//    * 
//    * <pre>
//    * struct getServiceUriRequest
//    * {
//    * }
//    * </pre>
//    * <p>
//    * Reply -
//    * </p>
//    * 
//    * <pre>
//    * struct getServiceUriReply
//    * {
//    *     string serviceUri;
//    *     string serviceHost;
//    *     long servicePort;
//    * }
//    * </pre>
//    */
//   public void handleOenGetControlUri(ServerRequest request, ServerReply reply) throws ServerException
//   {
//      controlService.handleOenGetControlUri(request, reply);
//   }
//
//   /**
//    * <p>
//    * Handler for the OenStartChannel messages.
//    * </p>
//    * <p>
//    * Request -
//    * </p>
//    * 
//    * <pre>
//    * struct cycleChannelRequest
//    * {
//    *     list (comchannel) comchannels;
//    * }
//    * </pre>
//    * <p>
//    * Reply -
//    * </p>
//    * 
//    * <pre>
//    * struct cycleChannelReply
//    * {
//    * }
//    * </pre>
//    */
//   public void handleOenStartChannel(ServerRequest request, ServerReply reply) throws ServerException
//   {
//      controlService.handleOenStartChannel(request, reply);
//   }
//
//   /**
//    * <p>
//    * Handler for the OenStopChannel messages.
//    * </p>
//    * <p>
//    * Request -
//    * </p>
//    * 
//    * <pre>
//    * struct cycleChannelRequest
//    * {
//    *     list (comchannel) comchannels;
//    * }
//    * </pre>
//    * <p>
//    * Reply -
//    * </p>
//    * 
//    * <pre>
//    * struct cycleChannelReply
//    * {
//    * }
//    * </pre>
//    */
//   public void handleOenStopChannel(ServerRequest request, ServerReply reply) throws ServerException
//   {
//      controlService.handleOenStopChannel(request, reply);
//   }
//   
//   /**
//    * <p>
//    * Handler for the OenManageQueue messages.
//    * </p>
//    * <p>
//    * Request -
//    * </p>
//    * 
//    * <pre>
//    * struct modifyQueueRequest
//    * {
//    *     string comchannel_name;
//    *     long action;
//    *     list (queue_entry) queue_entries;
//    * }
//    * </pre>
//    * <p>
//    * Reply -
//    * </p>
//    * 
//    * <pre>
//    * struct modifyQueueReply
//    * {
//    *     long status;
//    *     string error_text;
//    * }
//    * </pre>
//    */
//   public void handleOenManageQueue(ServerRequest request, ServerReply reply) throws ServerException
//   {
//      controlService.handleOenManageQueue(request, reply);
//   }
//   
//   /**
//    * <p>
//    * Handler for the OenPortScan messages.
//    * </p>
//    * <p>
//    * Request -
//    * </p>
//    * 
//    * <pre>
//    * struct portScanRequest
//    * {
//    *    string host;
//    *    long port_range_low;
//    *    long port_range_high;
//    *    short scan_strategy;
//    *    short max_available;
//    * }
//    * </pre>
//    * <p>
//    * Reply -
//    * </p>
//    * 
//    * <pre>
//    * struct portScanReply
//    * {
//    *    string host;
//    *    long port_range_low;
//    *    long port_range_high;
//    *    short scan_strategy;
//    *    short max_available;
//    *    list (portInfo) port_infos
//    * }
//    * </pre>
//    */
//   public void handleOenPortScan(ServerRequest request, ServerReply reply) throws ServerException
//   {
//      try
//      {
//         controlService.handleOenPortScan(request, reply);
//      }
//      catch (UnknownHostException e)
//      {
//         
//         // TODO Auto-generated catch block e.printStackTrace();
//         
//      }
//   }
//}
