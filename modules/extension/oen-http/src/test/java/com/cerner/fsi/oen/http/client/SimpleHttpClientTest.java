package com.cerner.fsi.oen.http.client;

import org.apache.commons.io.IOUtils;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import static com.github.tomakehurst.wiremock.client.WireMock.*;

public abstract class SimpleHttpClientTest extends BaseHttpClientTest
{
   @Test
   public void testHttpPost_echoRequest_returnStatus200()
           throws HttpClientException, IOException, URISyntaxException
   {
      String testMessage = createTestMessage(SIMPLE_TEST_MESSAGE);
      byte[] testMessageBytes = testMessage.getBytes("UTF-8");

      stubFor(post(urlEqualTo("/test"))
              .withRequestBody(equalTo(testMessage))
              .willReturn(aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "text/plain")
                      .withBody(testMessage)));

      HttpClientRequest request = httpClient.createRequest();
      request.setMethod(HttpClientRequest.RequestMethod.POST);
      request.getEntity().setMimeType("text/plain");
      request.getEntity().setContent(new ByteArrayInputStream(testMessageBytes));
      request.getEntity().setLength(testMessageBytes.length);

      request.getParameters().setRequestUri(testUtils.new URIRequestBuilder().path("/test").build());

      HttpClientResponse response = request.execute();

      Assert.assertEquals(testMessage, IOUtils.toString(response.getEntity().getContent(), Charset.forName("UTF-8")));
   }

}
