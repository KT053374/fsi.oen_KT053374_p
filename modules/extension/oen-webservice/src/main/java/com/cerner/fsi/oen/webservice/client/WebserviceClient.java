package com.cerner.fsi.oen.webservice.client;

import javax.xml.namespace.QName;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Service;

import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.Initializable;

public interface WebserviceClient extends Initializable, Disposable
{
   /**
    * Initializes the {@link WebserviceClient}. The client's {@link ServiceConfig} is used to initialize a new {@link Service}
    * instance to be used internally by the client.
    * 
    * @throws WebserviceClientInitException
    *            there is a problem initializing the client's implementation
    * @see com.cerner.fsi.oen.common.state.Initializable#init()
    */
   @Override
   void init() throws WebserviceClientInitException;

   /**
    * Create a new {@link WebserviceClientRequest} with a port name that identifies a {@link PortConfig} on the client's
    * {@link ServiceConfig}. The configuration is used to initialize a new {@link Dispatch} instance to be used internally by the
    * request.
    * 
    * @param portName
    *           {@link QName} that identifies a {@link PortConfig} on the client's {@link ServiceConfig} with the same port name.
    * @return {@link WebserviceClientRequest}
    * @throws WebserviceClientInitException
    *            there is a problem initializing the client's implementation
    * @throws IllegalStateException
    *            client has not been initialized or has been disposed
    * @throws IllegalArgumentException
    *            portName failed to identify a port
    */
   WebserviceClientRequest createRequest(QName portName) throws WebserviceClientInitException;

   /**
    * @see com.cerner.fsi.oen.common.state.Disposable#dispose()
    */
   @Override
   void dispose();

   /**
    * Returns the Service-level configuration for the {@link WebserviceClient}.
    * 
    * @return {@link ServiceConfig}
    */
   ServiceConfig getServiceConfig();
}
