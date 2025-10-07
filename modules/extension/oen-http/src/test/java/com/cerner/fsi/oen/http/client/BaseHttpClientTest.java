package com.cerner.fsi.oen.http.client;

import com.cerner.fsi.oen.http.client.test.HttpClientTestUtils;
import com.github.tomakehurst.wiremock.junit.WireMockRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;

import java.net.URISyntaxException;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.Assert.assertTrue;

public abstract class BaseHttpClientTest
{
   @Rule
   public WireMockRule wireMockRule = new WireMockRule(wireMockConfig().dynamicPort().dynamicHttpsPort());

   protected static final String SIMPLE_TEST_MESSAGE = "This is a test message.";

   protected static int messageCount;

   protected HttpClient httpClient;

   protected int port;

   protected int httpsPort;

   protected HttpClientTestUtils testUtils;

   @Before
   public void setUp() throws Exception
   {
      port = wireMockRule.port();
      httpsPort = wireMockRule.httpsPort();

      testUtils = new HttpClientTestUtils(port, httpsPort);

      stubFor(get(urlEqualTo("/"))
              .withHeader("Accept", equalTo("text/json"))
              .willReturn(aResponse()
                      .withStatus(200)
                      .withHeader("Content-Type", "text/json")
                      .withBody("{}")));

      setupClient();
   }

   private void setupClient() throws HttpClientInitException, URISyntaxException
   {
      HttpClientFactory httpClientFactory = getHttpClientFactory();

      httpClient = httpClientFactory.createHttpClient();

      HttpClientConfig config = httpClient.getConfig();
      config.setMaxConnections(1);

      HttpRequestParameters defaultRequestParameters = config.getDefaultRequestParameters();
      defaultRequestParameters.setUserAgent("JUNIT-" + getClass().getName());
      defaultRequestParameters.setContentCharset("UTF-8");

      httpClient.init();
      assertTrue(httpClient.isInit());
   }

   @After
   public void tearDown() throws HttpClientException
   {
      if (httpClient != null)
      {
         httpClient.dispose();
      }
   }

   protected abstract HttpClientFactory getHttpClientFactory();

   protected static String createTestMessage(String baseMessage)
   {
      return baseMessage + "-" + messageCount++;
   }
}
