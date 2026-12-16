function fn() {
  return {
    baseUrl: karate.properties['baseUrl'],
    apiKey: karate.properties['apiKey'],
    expiredApiKey: karate.properties['expiredApiKey']
  };
}
