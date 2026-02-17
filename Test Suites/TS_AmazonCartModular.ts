<?xml version="1.0" encoding="UTF-8"?>
<TestSuiteEntity>
   <description>Modular Amazon.eg cart automation - runs individual test cases sequentially</description>
   <name>TS_AmazonCartModular</name>
   <tag>amazon,modular</tag>
   <isRerun>false</isRerun>
   <mailRecipient></mailRecipient>
   <numberOfRerun>0</numberOfRerun>
   <pageLoadTimeout>30</pageLoadTimeout>
   <pageLoadTimeoutDefault>true</pageLoadTimeoutDefault>
   <rerunFailedTestCasesOnly>false</rerunFailedTestCasesOnly>
   <rerunImmediately>true</rerunImmediately>
   <testSuiteGuid>ts-modular-guid</testSuiteGuid>
   <testCaseLink>
      <guid>tc01-iphone17-guid</guid>
      <isReuseDriver>true</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/TC01_SearchIPhone17AndAddToCart</testCaseId>
   </testCaseLink>
   <testCaseLink>
      <guid>tc02-airpods-guid</guid>
      <isReuseDriver>true</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/TC02_SearchAirPodsAndAddToCart</testCaseId>
   </testCaseLink>
   <testCaseLink>
      <guid>tc03-cart-total-guid</guid>
      <isReuseDriver>true</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/TC03_AssertCartPricesAndTotal</testCaseId>
   </testCaseLink>
</TestSuiteEntity>
