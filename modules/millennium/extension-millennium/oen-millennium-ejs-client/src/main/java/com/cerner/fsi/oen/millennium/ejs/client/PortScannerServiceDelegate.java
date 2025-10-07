package com.cerner.fsi.oen.millennium.ejs.client;

import java.util.ArrayList;
import java.util.List;

import com.cerner.fsi.oen.millennium.ejs.client.PortScannerServiceDelegate.PortScanInfo.ScanStatusInfo;
import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.client.ServiceDelegate;
import com.cerner.system.enterprise.data.Instance;

public class PortScannerServiceDelegate implements ServiceDelegate {


	public static final String REQUEST_NUMBER = "1244008";
	
	private String hostName;
	private int portRangeLow;
	private int portRangeHigh;
	private int startPortRange;
	private int maxAvailable;
	private int scanStrategy;
	
	public PortScannerServiceDelegate(String hostName, int portRangeLow,
			int portRangeHigh,int startPortRange, int maxAvailable, int scanStrategy) {
		super();
		this.hostName = hostName;
		this.portRangeLow = portRangeLow;
		this.portRangeHigh = portRangeHigh;
		this.startPortRange = startPortRange;
		this.maxAvailable = maxAvailable;
		this.scanStrategy = scanStrategy;
	}
	
	@Override
	public void begin(ServiceCall call) {


	}

	@Override
	public void prepare(Instance req) {
		
		req.setString(I_OenControl.portScanRequest.HOST, hostName);
		req.setLong(I_OenControl.portScanRequest.PORT_RANGE_LOW, portRangeLow);
		req.setLong(I_OenControl.portScanRequest.PORT_RANGE_HIGH, portRangeHigh);
		req.setLong(I_OenControl.portScanRequest.START_PORT, startPortRange);
		req.setShort(I_OenControl.portScanRequest.MAX_AVAILABLE, maxAvailable);
		req.setShort(I_OenControl.portScanRequest.SCAN_STRATEGY, scanStrategy);
	
	}

	@Override
	public Object translate(Instance rep) {
		
		PortScanInfo portScanInfo = new PortScanInfo();
		portScanInfo.hostName = rep.getString(I_OenControl.portScanReply.HOST);
		portScanInfo.portNumberRangeLow = (int) rep.getLong(I_OenControl.portScanReply.PORT_RANGE_LOW);
		portScanInfo.portNumberRangeHigh = (int) rep.getLong(I_OenControl.portScanReply.PORT_RANGE_HIGH);
		portScanInfo.startPort = (int) rep.getLong(I_OenControl.portScanReply.START_PORT);
		portScanInfo.maxAvailable = rep.getShort(I_OenControl.portScanReply.MAX_AVAILABLE);
		portScanInfo.scanStrategy = rep.getShort(I_OenControl.portScanReply.SCAN_STRATEGY);
	
		List<ScanStatusInfo> resultPortStatusList = new ArrayList<ScanStatusInfo>();
		List<Instance> portStatusList = rep.getList(I_OenControl.portScanReply.PORT_INFOS).values();
		
		for(Instance port : portStatusList) {
		   
		   ScanStatusInfo status = new ScanStatusInfo();
		   status.portNumber = port.getLong(0);
		   status.portStatus = port.getString(1);
		   resultPortStatusList.add(status);
		   
		}
		portScanInfo.statusInfo = resultPortStatusList;
		
		return portScanInfo;
	}

	@Override
	public void error(Exception e) {
		// TODO Auto-generated method stub

	}

	@Override
	public void end() {
		// TODO Auto-generated method stub

	}
	
	public static class PortScanInfo{

      private String hostName;
		private int portNumberRangeLow;
		private int portNumberRangeHigh;
		private int startPort;
		private int scanStrategy;
		private int maxAvailable;
		private List<ScanStatusInfo> statusInfo; 
		
      public String getHostName()
      {
         return hostName;
      }

      public int getPortNumberRangeLow()
      {
         return portNumberRangeLow;
      }


      public int getPortNumberRangeHigh()
      {
         return portNumberRangeHigh;
      }


      public int getStartPort()
      {
         return startPort;
      }


      public int getScanStrategy()
      {
         return scanStrategy;
      }


      public int getMaxAvailable()
      {
         return maxAvailable;
      }


      public List<ScanStatusInfo> getStatusInfo()
      {
         return statusInfo;
      }
		
		public static class ScanStatusInfo{
			private long portNumber;
			private String portStatus;
			
			public ScanStatusInfo(){
				
			}

			public void setPortNumber(long portNumber) {
				this.portNumber = portNumber;
			}

			public long getPortNumber() {
				return portNumber;
			}

			public void setPortStatus(String portStatus) {
				this.portStatus = portStatus;
			}

			public String getPortStatus() {
				return portStatus;
			}
			
		}
		
	}

}
