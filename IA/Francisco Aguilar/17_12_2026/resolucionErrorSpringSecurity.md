Toma el rol de un programador experto en Spring Boot y Spring Security con JWT y ayudame a resolver el siguiente error. Devuelveme las instrucciones paso a paso.

"C:\Program Files\Java\jdk-25.0.4.1\bin\java.exe" -XX:TieredStopAtLevel=1 -Dspring.output.ansi.enabled=always "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA\lib\idea_rt.jar=64862" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\4.2.0\spring-boot-starter-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter\4.2.0\spring-boot-starter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-logging\4.2.0\spring-boot-starter-logging-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-classic\1.6.6\logback-classic-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\ch\qos\logback\logback-core\1.6.6\logback-core-1.6.6.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.26.1\log4j-to-slf4j-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\logging\log4j\log4j-api\2.26.1\log4j-api-2.26.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\jul-to-slf4j\2.0.20\jul-to-slf4j-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\4.2.0\spring-boot-autoconfigure-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\annotation\jakarta.annotation-api\3.0.0\jakarta.annotation-api-3.0.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\yaml\snakeyaml\2.7\snakeyaml-2.7.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\4.2.0\spring-boot-starter-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\zaxxer\HikariCP\7.1.0\HikariCP-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\slf4j\slf4j-api\2.0.20\slf4j-api-2.0.20.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-jpa\4.2.0\spring-boot-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-data-commons\4.2.0\spring-boot-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-persistence\4.2.0\spring-boot-persistence-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-commons\4.2.0\spring-data-commons-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-hibernate\4.2.0\spring-boot-hibernate-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jpa\4.2.0\spring-boot-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.2.0\jakarta.persistence-api-3.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\orm\hibernate-core\7.4.15.Final\hibernate-core-7.4.15.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\models\hibernate-models\1.1.2\hibernate-models-1.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.9\jaxb-runtime-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.9\jaxb-core-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\glassfish\jaxb\txw2\4.0.9\txw2-4.0.9.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-orm\7.1.0\spring-orm-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\data\spring-data-jpa\4.2.0\spring-data-jpa-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-context\7.1.0\spring-context-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-tx\7.1.0\spring-tx-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\antlr\antlr4-runtime\4.13.2\antlr4-runtime-4.13.2.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aspects\7.1.0\spring-aspects-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\aspectj\aspectjweaver\1.9.27\aspectjweaver-1.9.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jdbc\4.2.0\spring-boot-jdbc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot\4.2.0\spring-boot-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-sql\4.2.0\spring-boot-sql-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-transaction\4.2.0\spring-boot-transaction-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-jdbc\7.1.0\spring-jdbc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-security\4.2.0\spring-boot-starter-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-security\4.2.0\spring-boot-security-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-config\7.2.0\spring-security-config-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-core\7.2.0\spring-security-core-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-crypto\7.2.0\spring-security-crypto-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\security\spring-security-web\7.2.0\spring-security-web-7.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-expression\7.1.0\spring-expression-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-aop\7.1.0\spring-aop-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-beans\7.1.0\spring-beans-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-core\7.1.0\spring-core-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\commons-logging\commons-logging\1.4.0\commons-logging-1.4.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jspecify\jspecify\1.0.1\jspecify-1.0.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-validation\4.2.0\spring-boot-starter-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-validation\4.2.0\spring-boot-validation-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\11.0.27\tomcat-embed-el-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\hibernate\validator\hibernate-validator\9.1.6.Final\hibernate-validator-9.1.6.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\validation\jakarta.validation-api\3.1.1\jakarta.validation-api-3.1.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\jboss\logging\jboss-logging\3.6.3.Final\jboss-logging-3.6.3.Final.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\classmate\1.8.0\classmate-1.8.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-webmvc\4.2.0\spring-boot-starter-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-jackson\4.2.0\spring-boot-starter-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-jackson\4.2.0\spring-boot-jackson-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-databind\3.1.8\jackson-databind-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\tools\jackson\core\jackson-core\3.1.8\jackson-core-3.1.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\4.2.0\spring-boot-starter-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat-runtime\4.2.0\spring-boot-starter-tomcat-runtime-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\11.0.27\tomcat-embed-core-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\11.0.27\tomcat-embed-websocket-11.0.27.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-tomcat\4.2.0\spring-boot-tomcat-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-http-converter\4.2.0\spring-boot-http-converter-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-web\7.1.0\spring-web-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-observation\1.18.0\micrometer-observation-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\micrometer\micrometer-commons\1.18.0\micrometer-commons-1.18.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-webmvc\4.2.0\spring-boot-webmvc-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-servlet\4.2.0\spring-boot-servlet-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\spring-webmvc\7.1.0\spring-webmvc-7.1.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\h2database\h2\2.5.252\h2-2.5.252.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\postgresql\postgresql\42.7.14\postgresql-42.7.14.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\checkerframework\checker-qual\3.55.1\checker-qual-3.55.1.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\projectlombok\lombok\1.18.48\lombok-1.18.48.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.5\jakarta.xml.bind-api-4.0.5.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\net\bytebuddy\byte-buddy\1.18.17\byte-buddy-1.18.17.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\org\springframework\boot\spring-boot-web-server\4.2.0\spring-boot-web-server-4.2.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-api\0.13.0\jjwt-api-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-impl\0.13.0\jjwt-impl-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\io\jsonwebtoken\jjwt-jackson\0.13.0\jjwt-jackson-0.13.0.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.21.8\jackson-databind-2.21.8.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.21\jackson-annotations-2.21.jar;C:\Users\aguilar.cifra25_tria\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.21.8\jackson-core-2.21.8.jar com.salesianos.dam.oposiciones.OposicionesApplication



. ____ _ __ _ _

/\\ / ___'_ __ _ _(_)_ __ __ _ \ \ \ \

( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \

\\/ ___)| |_)| | | | | || (_| | ) ) ) )

' |____| .__|_| |_|_| |_\__, | / / / /

=========|_|==============|___/=/_/_/_/



:: Spring Boot :: (v4.2.0)



2026-12-17T13:36:09.235+01:00 INFO 12844 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : Starting OposicionesApplication using Java 25.0.4.1 with PID 12844 (C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes started by aguilar.cifra25_tria in C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones)

2026-12-17T13:36:09.239+01:00 INFO 12844 --- [oposiciones] [ main] c.s.d.o.OposicionesApplication : The following 1 profile is active: "dev"

2026-12-17T13:36:10.076+01:00 INFO 12844 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.

2026-12-17T13:36:10.163+01:00 INFO 12844 --- [oposiciones] [ main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 79 ms. Found 8 JPA repository interfaces.

2026-12-17T13:36:10.728+01:00 INFO 12844 --- [oposiciones] [ main] o.s.boot.tomcat.TomcatWebServer : Tomcat initialized with port 8080 (http)

2026-12-17T13:36:10.742+01:00 INFO 12844 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Starting service [Tomcat]

2026-12-17T13:36:10.743+01:00 INFO 12844 --- [oposiciones] [ main] o.apache.catalina.core.StandardEngine : Starting Servlet engine: [Apache Tomcat/11.0.27]

2026-12-17T13:36:10.800+01:00 INFO 12844 --- [oposiciones] [ main] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed in 1505 ms

2026-12-17T13:36:10.815+01:00 ERROR 12844 --- [oposiciones] [ main] t.s.DeferredServletContainerInitializers : Error starting Tomcat context. Exception: org.springframework.beans.factory.UnsatisfiedDependencyException. Message: Error creating bean with name 'jwtAuthenticationFilter' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\seguridad\jwt\JwtAuthenticationFilter.class]: Unsatisfied dependency expressed through constructor parameter 0: Error creating bean with name 'jwtAccessTokenService': Injection of autowired dependencies failed

2026-12-17T13:36:10.835+01:00 INFO 12844 --- [oposiciones] [ main] o.apache.catalina.core.StandardService : Stopping service [Tomcat]

2026-12-17T13:36:10.847+01:00 WARN 12844 --- [oposiciones] [ main] ConfigServletWebServerApplicationContext : Exception encountered during context initialization - cancelling refresh attempt: org.springframework.context.ApplicationContextException: Unable to start web server

2026-12-17T13:36:10.852+01:00 INFO 12844 --- [oposiciones] [ main] .s.b.a.l.ConditionEvaluationReportLogger :



Error starting ApplicationContext. To display the condition evaluation report re-run your application with 'debug' enabled.

2026-12-17T13:36:10.870+01:00 ERROR 12844 --- [oposiciones] [ main] o.s.boot.SpringApplication : Application run failed



org.springframework.context.ApplicationContextException: Unable to start web server

at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.onRefresh(ServletWebServerApplicationContext.java:155) ~[spring-boot-web-server-4.2.0.jar:4.2.0]

at org.springframework.context.support.AbstractApplicationContext.refresh(AbstractApplicationContext.java:616) ~[spring-context-7.1.0.jar:7.1.0]

at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.refresh(ServletWebServerApplicationContext.java:131) ~[spring-boot-web-server-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.refresh(SpringApplication.java:742) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.refreshContext(SpringApplication.java:431) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:309) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:1354) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.SpringApplication.run(SpringApplication.java:1343) ~[spring-boot-4.2.0.jar:4.2.0]

at com.salesianos.dam.oposiciones.OposicionesApplication.main(OposicionesApplication.java:10) ~[classes/:na]

Caused by: org.springframework.boot.web.server.WebServerException: Unable to start embedded Tomcat

at org.springframework.boot.tomcat.TomcatWebServer.initialize(TomcatWebServer.java:138) ~[spring-boot-tomcat-4.2.0.jar:4.2.0]

at org.springframework.boot.tomcat.TomcatWebServer.<init>(TomcatWebServer.java:98) ~[spring-boot-tomcat-4.2.0.jar:4.2.0]

at org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory.getTomcatWebServer(TomcatServletWebServerFactory.java:417) ~[spring-boot-tomcat-4.2.0.jar:4.2.0]

at org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory.getWebServer(TomcatServletWebServerFactory.java:155) ~[spring-boot-tomcat-4.2.0.jar:4.2.0]

at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.createWebServer(ServletWebServerApplicationContext.java:178) ~[spring-boot-web-server-4.2.0.jar:4.2.0]

at org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext.onRefresh(ServletWebServerApplicationContext.java:152) ~[spring-boot-web-server-4.2.0.jar:4.2.0]

... 8 common frames omitted

Caused by: org.springframework.beans.factory.UnsatisfiedDependencyException: Error creating bean with name 'jwtAuthenticationFilter' defined in file [C:\Users\aguilar.cifra25_tria\Desktop\App-de-estudio-de-oposiciones-PROYECTO-INTERDISCIPLINAR-2-DAM\oposiciones\target\classes\com\salesianos\dam\oposiciones\seguridad\jwt\JwtAuthenticationFilter.class]: Unsatisfied dependency expressed through constructor parameter 0: Error creating bean with name 'jwtAccessTokenService': Injection of autowired dependencies failed

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:804) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.autowireConstructor(ConstructorResolver.java:240) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.autowireConstructor(AbstractAutowireCapableBeanFactory.java:1378) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBeanInstance(AbstractAutowireCapableBeanFactory.java:1217) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:563) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.boot.web.servlet.ServletContextInitializerBeans.getOrderedBeansOfType(ServletContextInitializerBeans.java:219) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.web.servlet.ServletContextInitializerBeans.addAsRegistrationBean(ServletContextInitializerBeans.java:173) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.web.servlet.ServletContextInitializerBeans.addAsRegistrationBean(ServletContextInitializerBeans.java:168) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.web.servlet.ServletContextInitializerBeans.addAdaptableBeans(ServletContextInitializerBeans.java:153) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.web.servlet.ServletContextInitializerBeans.<init>(ServletContextInitializerBeans.java:85) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.web.context.servlet.WebApplicationContextInitializer.initialize(WebApplicationContextInitializer.java:41) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.boot.tomcat.servlet.DeferredServletContainerInitializers.onStartup(DeferredServletContainerInitializers.java:43) ~[spring-boot-tomcat-4.2.0.jar:4.2.0]

at org.apache.catalina.core.StandardContext.startInternal(StandardContext.java:4636) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.util.LifecycleBase.start(LifecycleBase.java:170) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.ContainerBase$StartChild.call(ContainerBase.java:1204) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.ContainerBase$StartChild.call(ContainerBase.java:1200) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:328) ~[na:na]

at org.apache.tomcat.util.threads.InlineExecutorService.execute(InlineExecutorService.java:92) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:149) ~[na:na]

at org.apache.catalina.core.ContainerBase.startInternal(ContainerBase.java:732) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardHost.startInternal(StandardHost.java:807) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.util.LifecycleBase.start(LifecycleBase.java:170) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.ContainerBase$StartChild.call(ContainerBase.java:1204) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.ContainerBase$StartChild.call(ContainerBase.java:1200) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:328) ~[na:na]

at org.apache.tomcat.util.threads.InlineExecutorService.execute(InlineExecutorService.java:92) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at java.base/java.util.concurrent.AbstractExecutorService.submit(AbstractExecutorService.java:149) ~[na:na]

at org.apache.catalina.core.ContainerBase.startInternal(ContainerBase.java:732) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardEngine.startInternal(StandardEngine.java:201) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.util.LifecycleBase.start(LifecycleBase.java:170) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardService.startInternal(StandardService.java:433) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.util.LifecycleBase.start(LifecycleBase.java:170) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.core.StandardServer.startInternal(StandardServer.java:871) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.util.LifecycleBase.start(LifecycleBase.java:170) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.apache.catalina.startup.Tomcat.start(Tomcat.java:452) ~[tomcat-embed-core-11.0.27.jar:11.0.27]

at org.springframework.boot.tomcat.TomcatWebServer.initialize(TomcatWebServer.java:119) ~[spring-boot-tomcat-4.2.0.jar:4.2.0]

... 13 common frames omitted

Caused by: org.springframework.beans.factory.BeanCreationException: Error creating bean with name 'jwtAccessTokenService': Injection of autowired dependencies failed

at org.springframework.beans.factory.annotation.AutowiredAnnotationBeanPostProcessor.postProcessProperties(AutowiredAnnotationBeanPostProcessor.java:499) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.populateBean(AbstractAutowireCapableBeanFactory.java:1442) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.doCreateBean(AbstractAutowireCapableBeanFactory.java:600) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractAutowireCapableBeanFactory.createBean(AbstractAutowireCapableBeanFactory.java:523) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.lambda$doGetBean$0(AbstractBeanFactory.java:346) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultSingletonBeanRegistry.getSingleton(DefaultSingletonBeanRegistry.java:371) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.doGetBean(AbstractBeanFactory.java:344) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.getBean(AbstractBeanFactory.java:203) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveBean(DefaultListableBeanFactory.java:1229) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.doResolveDependency(DefaultListableBeanFactory.java:1710) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveDependency(DefaultListableBeanFactory.java:1657) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.resolveAutowiredArgument(ConstructorResolver.java:912) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.ConstructorResolver.createArgumentArray(ConstructorResolver.java:791) ~[spring-beans-7.1.0.jar:7.1.0]

... 53 common frames omitted

Caused by: org.springframework.util.PlaceholderResolutionException: Could not resolve placeholder 'jwt.secret' in value "${jwt.secret}"

at org.springframework.util.PlaceholderResolutionException.withValue(PlaceholderResolutionException.java:81) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.util.PlaceholderParser$ParsedValue.resolve(PlaceholderParser.java:296) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.util.PlaceholderParser.replacePlaceholders(PlaceholderParser.java:129) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.util.PropertyPlaceholderHelper.replacePlaceholders(PropertyPlaceholderHelper.java:96) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.core.env.AbstractPropertyResolver.doResolvePlaceholders(AbstractPropertyResolver.java:286) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.core.env.AbstractPropertyResolver.resolveRequiredPlaceholders(AbstractPropertyResolver.java:257) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.context.support.PropertySourcesPlaceholderConfigurer.lambda$processProperties$0(PropertySourcesPlaceholderConfigurer.java:184) ~[spring-context-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.AbstractBeanFactory.resolveEmbeddedValue(AbstractBeanFactory.java:972) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.doResolveDependency(DefaultListableBeanFactory.java:1678) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.support.DefaultListableBeanFactory.resolveDependency(DefaultListableBeanFactory.java:1657) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.annotation.AutowiredAnnotationBeanPostProcessor$AutowiredFieldElement.resolveFieldValue(AutowiredAnnotationBeanPostProcessor.java:764) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.annotation.AutowiredAnnotationBeanPostProcessor$AutowiredFieldElement.inject(AutowiredAnnotationBeanPostProcessor.java:748) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.annotation.InjectionMetadata.inject(InjectionMetadata.java:146) ~[spring-beans-7.1.0.jar:7.1.0]

at org.springframework.beans.factory.annotation.AutowiredAnnotationBeanPostProcessor.postProcessProperties(AutowiredAnnotationBeanPostProcessor.java:493) ~[spring-beans-7.1.0.jar:7.1.0]

... 65 common frames omitted





Process finished with exit code 1

La causa raíz del error está al final del stack trace:

Plaintext
Caused by: org.springframework.util.PlaceholderResolutionException: Could not resolve placeholder 'jwt.secret' in value "${jwt.secret}"
Tu clase JwtAccessTokenService está intentando inyectar una propiedad llamada jwt.secret (normalmente con @Value("${jwt.secret}")), pero Spring Boot no la encuentra en los archivos de configuración del perfil activo ("dev").

Sigue estos pasos para solucionarlo:

Paso 1: Localiza el archivo de propiedades activo
Ve a la carpeta src/main/resources de tu proyecto. Como en el log aparece:

The following 1 profile is active: "dev"

Spring Boot leerá primero application.properties (o .yml) y luego sobrescribirá/añadirá valores desde application-dev.properties (o .yml).

Paso 2: Define la propiedad jwt.secret
Abre tu archivo application-dev.properties (o application.properties si quieres que exista para todos los perfiles) y añade la clave secreta:

Si usas .properties:

Properties
# Clave secreta de al menos 32 caracteres (256 bits) para HS256
jwt.secret=cambia_esta_clave_por_una_cadena_larga_y_segura_de_al_menos_32_caracteres_123456
Si usas .yml:

YAML

Tree

Código
jwt:
  secret: cambia_esta_clave_por_una_cadena_larga_y_segura_de_al_menos_32_caracteres_123456
Importante sobre jjwt 0.13.0: Si tu código convierte el jwt.secret a clave con Decoders.BASE64.decode(secret), el valor debe ser una cadena válida en Base64 (de al menos 256 bits al decodificar). Si usa secret.getBytes(StandardCharsets.UTF_8), basta con una cadena normal de 32+ caracteres.

Paso 3: Comprueba si faltan otras propiedades de JWT
Antes de arrancar, revisa tu clase JwtAccessTokenService y busca todas las anotaciones @Value(...). Si también tienes algo como @Value("${jwt.duration}") o @Value("${jwt.expiration}"), añádelas en el mismo archivo para evitar que vuelva a fallar con otro PlaceholderResolutionException:

Properties
jwt.duration=86400
Paso 4: Revisa el nombre exacto de la propiedad
Asegúrate de que en application-dev.properties no haya un error tipográfico (por ejemplo jwt.secreto, security.jwt.secret o espacios de más) y que coincida exactamente con ${jwt.secret} en tu clase Java.

Paso 5: Vuelve a arrancar la aplicación
Guarda los cambios en el archivo de propiedades y ejecuta de nuevo OposicionesApplication en IntelliJ. Si el archivo se guarda correctamente en src/main/resources, Maven/IntelliJ lo copiará a target/classes y Spring Boot podrá crear los beans jwtAccessTokenService y jwtAuthenticationFilter sin error.

Te comparto mi clase



package com.salesianos.dam.oposiciones.seguridad.jwt;





import io.jsonwebtoken.JwtException;

import io.jsonwebtoken.JwtParser;

import io.jsonwebtoken.Jwts;

import io.jsonwebtoken.SignatureAlgorithm;

import io.jsonwebtoken.security.Keys;

import jakarta.annotation.PostConstruct;

import lombok.extern.java.Log;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.core.Authentication;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Service;



import javax.crypto.SecretKey;

import java.time.Instant;

import java.util.Date;

import java.util.List;



@Log

@Service

public class JwtAccessTokenService {



public static final String TOKEN_TYPE = "JWT";

public static final String TOKEN_HEADER = "Authorization";

public static final String TOKEN_PREFIX = "Bearer ";



// Authorization: Bearer xxx.yyyyyyy.zzzz



@Value("${jwt.secret}")

private String jwtSecret;



@Value("${jwt.access.duration}")

private Long jwtLifeInMinutes;





private JwtParser jwtParser;



private SecretKey secretKey;



@PostConstruct

public void init() {



secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());



jwtParser = Jwts.parser()

.verifyWith(secretKey)

.build();



log.info("Duración: %d".formatted(jwtLifeInMinutes*60));



}



public String generateAccessToken(Authentication authentication) {

UserDetails user = (UserDetails) authentication.getPrincipal();

String username = user.getUsername();

String role = List.of(user.getAuthorities())

.get(0).toString();



return Jwts.builder()

.header()

.add("type", TOKEN_TYPE)

.and()

.subject(username)

.claim("role", role)

.issuedAt(new Date())

.expiration(Date.from(Instant.now()

.plusSeconds(jwtLifeInMinutes*60)))

.signWith(secretKey)

.compact();



}



public boolean validateToken(String token) {



try {

Jwts.parser()

.verifyWith(secretKey)

.build()

.parseSignedClaims(token);

return true;

} catch (JwtException ex) {

System.err.println(ex.getMessage());

return false;

}



}



public String getUsernameFromToken(String token) {

try {

return Jwts.parser()

.verifyWith(secretKey)

.build()

.parseSignedClaims(token)

//.getBody()

.getPayload()

.getSubject();



} catch (JwtException ex) {

System.err.println(ex.getMessage());

throw ex;

}

}





}

Perfecto, al ver el código completo de JwtAccessTokenService se confirma exactamente qué dos propiedades necesita Spring Boot al arrancar:

Java
@Value("${jwt.secret}")
private String jwtSecret;

@Value("${jwt.access.duration}")
private Long jwtLifeInMinutes;
Además, en tu método init() haces:

Java
secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
Eso significa que jwt.secret no se decodifica en Base64, sino que se convierte directamente en bytes. Para HMAC-SHA256 (jjwt 0.13.0), la clave debe tener como mínimo 32 caracteres (256 bits) o Keys.hmacShaKeyFor(...) lanzará un WeakKeyException en cuanto resuelvas el error anterior.

Paso 1: Añade ambas propiedades en application-dev.properties (o application.properties)
Abre src/main/resources/application-dev.properties (porque tu perfil activo es "dev") y añade exactamente estas dos líneas:

Properties
# Mínimo 32 caracteres para HS256 (Keys.hmacShaKeyFor)
jwt.secret=unaClaveSecretaMuyLargaYSeguraParaOposicionesDAM2026_123456
# Duración del token en minutos (el código lo multiplica por 60 en init y generateAccessToken)
jwt.access.duration=60
Si usas application-dev.yml en lugar de .properties:

YAML

Tree

Código

jwt
:

Copy path
secret
:
unaClaveSecretaMuyLargaYSeguraParaOposicionesDAM2026_123456

Copy path

access
:

Copy path
duration
:
60

Copy path
Paso 2: Guarda y vuelve a arrancar
Guarda el archivo (Ctrl + S) y ejecuta de nuevo OposicionesApplication en IntelliJ. Con eso se crearán jwtAccessTokenService y jwtAuthenticationFilter correctamente.

Pequeña mejora recomendada en tu clase (no es la causa del error)
Ya que tienes guardado el atributo jwtParser inicializado en @PostConstruct:

En validateToken y getUsernameFromToken estás volviendo a hacer Jwts.parser().verifyWith(secretKey).build(), cuando podrías reutilizar directamente jwtParser.parseSignedClaims(token).

En generateAccessToken, List.of(user.getAuthorities()).get(0).toString() te devolverá algo como [ROLE_USER] (con corchetes) porque mete la colección entera dentro de una lista de un elemento. Si quieres el rol limpio (ROLE_USER), usa:

Java
String role = user.getAuthorities().iterator().next().getAuthority();
Actualmente esta asi # Perfil dev: para trabajar en local

# Base de datos H2 en memoria (se borra al parar la aplicación)

spring.datasource.url=jdbc:h2:mem:oposiciones;DB_CLOSE_DELAY=-1

spring.datasource.username=sa

spring.datasource.password=



# Hibernate crea las tablas al arrancar y las borra al parar

spring.jpa.hibernate.ddl-auto=create-drop



# Ver las consultas SQL en la consola

spring.jpa.show-sql=true

spring.jpa.properties.hibernate.format_sql=true

Te faltan exactamente las dos propiedades que lee tu JwtAccessTokenService (jwt.secret y jwt.access.duration).

Paso 1: Deja tu application-dev.properties así
Copia y pega este bloque al final de tu archivo:

Properties
# Perfil dev: para trabajar en local
# Base de datos H2 en memoria (se borra al parar la aplicación)
spring.datasource.url=jdbc:h2:mem:oposiciones;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.password=

# Hibernate crea las tablas al arrancar y las borra al parar
spring.jpa.hibernate.ddl-auto=create-drop

# Ver las consultas SQL en la consola
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Configuración JWT (mínimo 32 caracteres para HS256)
jwt.secret=unaClaveSecretaMuyLargaYSeguraParaOposicionesDAM2026_123456
jwt.access.duration=60
Paso 2: Guarda y ejecuta
Pulsa Ctrl + S en IntelliJ para guardar application-dev.properties.

Vuelve a ejecutar OposicionesApplication.

Con eso desaparecerá el error Could not resolve placeholder 'jwt.secret' in value "${jwt.secret}" y tu aplicación arrancará en el puerto 8080.

Arreglado. Ha surgido un nuevo error

Error starting ApplicationContext. To display the condition evaluation report re-run your application with 'debug' enabled.

2026-12-17T13:44:42.798+01:00 ERROR 1932 --- [oposiciones] [ main] o.s.b.d.LoggingFailureAnalysisReporter :



***************************

APPLICATION FAILED TO START

***************************



Description:



Parameter 1 of constructor in com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter required a bean of type 'org.springframework.security.core.userdetails.UserDetailsService' that could not be found.





Action:



Consider defining a bean of type 'org.springframework.security.core.userdetails.UserDetailsService' in your configuration.





Process finished with exit code 1

El error ahora es muy claro:

Plaintext
Parameter 1 of constructor in com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter required a bean of type 'org.springframework.security.core.userdetails.UserDetailsService' that could not be found.
Tu JwtAuthenticationFilter está pidiendo un bean de tipo UserDetailsService (el segundo parámetro del constructor), pero Spring Boot no encuentra ninguna implementación registrada en tu proyecto.

Sigue estos pasos para solucionarlo:

Paso 1: Crea una clase que implemente UserDetailsService
Si todavía no tienes un servicio que cargue los usuarios desde tu base de datos (UsuarioRepository), crea una clase (por ejemplo CustomUserDetailsService dentro de tu paquete de seguridad) con la anotación @Service:

Java
package com.salesianos.dam.oposiciones.seguridad;

import com.salesianos.dam.oposiciones.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return usuarioRepository.findByEmail(email)
                .map(usuario -> org.springframework.security.core.userdetails.User.builder()
                        .username(usuario.getEmail())
                        .password(usuario.getPassword())
                        .roles(usuario.getRol().name())
                        .disabled(!usuario.isActivo())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
    }
}
Paso 2: Añade el método findByEmail en UsuarioRepository (si no lo tienes)
Asegúrate de que tu interfaz UsuarioRepository tenga este método para buscar por el campo email de tu entidad Usuario:

Java
Optional<Usuario> findByEmail(String email);
(Nota: Si en tu proyecto Usuario ya implementa UserDetails directamente, en el Paso 1 puedes devolver directamente usuarioRepository.findByEmail(email).orElseThrow(...) sin necesidad de usar .map(...)).

Paso 3: Comprueba que no falte @Service ni esté fuera del paquete base
La clase CustomUserDetailsService debe llevar @Service (o @Component) para que Spring la registre como bean.

Debe estar dentro de un subpaquete de com.salesianos.dam.oposiciones (donde está OposicionesApplication).

Paso 4: Guarda y arranca
Guarda los archivos y vuelve a ejecutar OposicionesApplication. Con esto Spring encontrará automáticamente el bean de UserDetailsService y se lo inyectará a JwtAuthenticationFilter.

Ya tengo un servicio para eso

package com.salesianostriana.dam.jwt.security;



import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.security.core.userdetails.User;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.provisioning.InMemoryUserDetailsManager;



@Configuration

@RequiredArgsConstructor

public class ConfigUserDetailsService {



private final PasswordEncoder passwordEncoder;





@Bean

public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {

UserDetails usuarioEstandar = User.builder()

.username("user")

.password(passwordEncoder.encode("user123"))

.roles("USER")

.build();



UserDetails usuarioAdmin = User.builder()

.username("admin")

.password(passwordEncoder.encode("admin123"))

.roles("USER", "ADMIN")

.build();



return new InMemoryUserDetailsManager(usuarioEstandar, usuarioAdmin);

}

}

El problema está en la primera línea de esa clase:

Java
package com.salesianostriana.dam.jwt.security;
Tu aplicación principal (OposicionesApplication) está en el paquete:

Java
package com.salesianos.dam.oposiciones;
Por defecto, @SpringBootApplication solo escanea su propio paquete (com.salesianos.dam.oposiciones) y sus subpaquetes. Como ConfigUserDetailsService está en com.salesianostriana.dam.jwt.security (probablemente porque lo copiaste de otro proyecto o de clase), Spring Boot lo ignora por completo al arrancar y nunca registra el @Bean de UserDetailsService.

Solución paso a paso
Mueve la clase ConfigUserDetailsService.java dentro de un subpaquete de tu proyecto, por ejemplo:
src/main/java/com/salesianos/dam/oposiciones/seguridad/

Actualiza la primera línea de la clase para que coincida con la nueva ruta:

Java
package com.salesianos.dam.oposiciones.seguridad;
Pequeña mejora en esa misma clase: tienes private final PasswordEncoder passwordEncoder; inyectado por @RequiredArgsConstructor y también pasado como parámetro en el método userDetailsService(PasswordEncoder passwordEncoder). Quita el atributo private final y @RequiredArgsConstructor (o quita el parámetro del método) para evitar redundancias y posibles dependencias circulares. Así queda más limpio:

Java
package com.salesianos.dam.oposiciones.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class ConfigUserDetailsService {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails usuarioEstandar = User.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .roles("USER")
                .build();

        UserDetails usuarioAdmin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("USER", "ADMIN")
                .build();

        return new InMemoryUserDetailsManager(usuarioEstandar, usuarioAdmin);
    }
}
Guarda y arranca de nuevo OposicionesApplication. Ahora Spring Boot sí escaneará ConfigUserDetailsService, creará el bean UserDetailsService y se lo inyectará sin problemas a JwtAuthenticationFilter.

En mi web de angular me aparece que no se pudo conectar con la api de Spring. Aparece un error 403

El error 403 (Forbidden) indica que tu aplicación de Angular sí está llegando al backend de Spring Boot, pero Spring Security está bloqueando la petición porque no está autenticada o porque no tiene el CORS habilitado a nivel de filtro de seguridad.

Como tienes spring-boot-starter-security en tu pom.xml, por defecto Spring Security protege todos los endpoints. Sigue estos pasos para solucionarlo:

Paso 1: Revisa tu clase de configuración de seguridad (SecurityFilterChain)
Asegúrate de que en tu clase de configuración (anotada con @Configuration y @EnableWebSecurity) tengas:

.cors(Customizer.withDefaults()) activado.

.csrf(csrf -> csrf.disable()) (imprescindible para APIs REST sin sesión / con JWT, o las peticiones POST, PUT y DELETE darán 403).

Las rutas públicas permitidas con .permitAll() (por ejemplo, /auth/**, /login, o /etiquetas/** si quieres probarla sin token por ahora).

Java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/auth/**", "/error").permitAll()
                    // Si aún no envías el token JWT desde Angular en /etiquetas:
                    .requestMatchers("/etiquetas/**").permitAll()
                    .anyRequest().authenticated()
            )
            // Asegúrate de tener registrado tu filtro JWT aquí
            // .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
}
Verificación: Al reiniciar el backend, la consola no debe mostrar errores al construir el SecurityFilterChain.

Paso 2: Configura un bean CorsConfigurationSource global
Aunque tu EtiquetaController ya tiene @CrossOrigin(origins = "http://localhost:4200"), las peticiones pasan primero por los filtros de Spring Security antes de llegar al controlador. Definir un CorsConfigurationSource global asegura que el navegador reciba las cabeceras CORS incluso en peticiones preflight (OPTIONS).

Añade este bean en tu clase de seguridad:

Java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:4200"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
Verificación: Al abrir las DevTools del navegador (F12 → pestaña Network / Red) y recargar Angular, la petición a http://localhost:8080/etiquetas ya no debe aparecer bloqueada por CORS ni devolver 403.

Paso 3: Si la ruta sí debe estar protegida con JWT
Si quieres mantener .anyRequest().authenticated() para /etiquetas/**, entonces el 403 ocurre porque Angular no está enviando la cabecera Authorization: Bearer <token> en la petición.

En ese caso:

Comprueba en Angular que tienes un HttpInterceptor registrado en app.config.ts que añada el token JWT a las cabeceras de cada petición.

Asegúrate de haber iniciado sesión antes para que el token exista en memoria o localStorage.

Toma el Rol de un experto en Angular y ayudame a crear un Login con el aspecto de esta imagen. Voy a mandarte mi servicio, no me respondas hasta tenerlo. Si vas a asumir algo preguntame primero para pasarte el codigo u informacion

Entendido. No te generaré el código del Login todavía; quedo a la espera de que me pases tu servicio (y también la imagen si aún no la has adjuntado, porque en este mensaje no aparece ninguna imagen cargada).

Mientras tanto, para no asumir nada cuando me pases el servicio, confírmame estos detalles (o pásame el código):

La imagen de referencia: no llegó adjunta en el mensaje. Cuando puedas, súbela para replicar el diseño exacto.

Tu servicio de autenticación: pásame el archivo .ts (y la interfaz del request/response si va aparte).

¿Cómo prefieres los estilos y formularios? Veo que en otros componentes usas Bootstrap (bg-primary-subtle, btn, etc.) y standalone: true con Signals. ¿Quieres el Login con Bootstrap y Reactive Forms (FormBuilder / Validators) o con FormsModule?

Rutas y redirección: ¿a qué ruta debe redirigir tras iniciar sesión correctamente y qué ruta debe tener el propio componente de Login (ej. /login)?

Cuando me envíes la imagen y el servicio, me pongo con ello.

import { Injectable, inject } from '@angular/core';

import { HttpClient, HttpParams } from '@angular/common/http';

import { Observable } from 'rxjs';

import {

Usuario,

UsuarioCreateRequest,

UsuarioUpdateRequest,

} from '../interfaces/usuario';

import { environment } from '../../environments/environment';



@Injectable({

providedIn: 'root',

})

export class UsuarioService {

private readonly http = inject(HttpClient);

private readonly apiUrl = `${environment.apiUrl}/usuarios`;



getAll(soloActivos?: boolean): Observable<Usuario[]> {

let params = new HttpParams();

if (soloActivos !== undefined) {

params = params.set('activo', soloActivos);

}

return this.http.get<Usuario[]>(this.apiUrl, { params });

}



getById(id: number): Observable<Usuario> {

return this.http.get<Usuario>(`${this.apiUrl}/${id}`);

}



create(payload: UsuarioCreateRequest): Observable<Usuario> {

return this.http.post<Usuario>(this.apiUrl, payload);

}



update(id: number, payload: UsuarioUpdateRequest): Observable<Usuario> {

return this.http.put<Usuario>(`${this.apiUrl}/${id}`, payload);

}



toggleActivo(id: number, activo: boolean): Observable<Usuario> {

return this.http.patch<Usuario>(`${this.apiUrl}/${id}/estado`, { activo });

}



delete(id: number): Observable<void> {

return this.http.delete<void>(`${this.apiUrl}/${id}`);

}

}

He revisado el UsuarioService que me has pasado, y antes de generar el código del componente Login prefiero no asumir nada y preguntarte exactamente lo que me falta:

La imagen del diseño: en esta conversación todavía no se ha adjuntado ninguna imagen de referencia para copiar el aspecto visual del Login. Cuando puedas, súbela.

Endpoint de Login (JWT) en el servicio: el UsuarioService que has enviado solo tiene el CRUD (/usuarios: getAll, getById, create, update, toggleActivo, delete), no tiene ningún método login(...). ¿Tienes ya un AuthService aparte o quieres que añadamos un método login (por ejemplo POST ${environment.apiUrl}/auth/login)? Si ya existe en Spring Boot, pásame:

La URL exacta del endpoint.

Los campos del JSON que envía (email + password o username + password).

Los campos del JSON que devuelve (por ejemplo { token, usuario } o { accessToken }).

Ruta y redirección: en tu app.routes.ts actual no aparece todavía la ruta /login y la raíz redirige a 'usuarios'. ¿Quieres que el Login esté en /login y que tras iniciar sesión redirija a /usuarios (o a otra ruta)?

Estilos: confirmo que usas componentes standalone con Signals; ¿lo hago con Bootstrap + Reactive Forms (FormBuilder / Validators) o con FormsModule?

En cuanto me pases la imagen y me confirmes esos 3 puntos, te genero el componente de Login (.ts, .html y .css) listo para pegar.

import { Routes } from '@angular/router';

import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';

import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';

import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';

import { TestsPage } from './components/test/tests-page/tests-page';

import { TestForm } from './components/test/test-form/test-form';

import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';

import { ExamenPage } from './components/realizaciones/examen-page/examen-page';

import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';



export const routes: Routes = [

{ path: '', redirectTo: 'usuarios', pathMatch: 'full' },

{ path: 'usuarios', component: UsuarioPage },

{ path: 'etiquetas', component: EtiquetaPage },

{ path: 'etiquetas/nueva', component: NuevaEtiquetaComponent },

{ path: 'test', component: TestsPage },

{ path: 'test/nuevo', component: TestForm},

{path: 'test/:id', component: TestDetailPage},

{ path: 'test/nuevo', component: TestForm },

{ path: 'realizaciones', component: PanelEstadisticasPage },

{ path: 'examen/:testId', component: ExamenPage },

{

path: 'preguntas/nueva',

loadComponent: () =>

import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),

},

{

path: 'preguntas/:id/editar',

loadComponent: () =>

import('./components/pregunta/pregunta-editar/pregunta-editar').then((m) => m.PreguntaEditar),

},

{

path: 'preguntas/:id',

loadComponent: () =>

import('./components/pregunta/pregunta-detalle/pregunta-detalle').then((m) => m.PreguntaDetalle),

},

{

path: 'preguntas',

loadComponent: () =>

import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),

},

{ path: '**', redirectTo: 'usuarios' },

];

¡Ahora sí tengo la imagen (OpoBase · Iniciar sesión) y tu app.routes.ts!

Aquí tienes el componente Login listo para copiar y pegar, replicando fielmente el diseño de la captura (logo O + OpoBase, título centrado, inputs con iconos de correo/candado, botón para mostrar/ocultar contraseña, enlace ¿Olvidaste tu contraseña?, casilla Recordar mi sesión, botón azul Entrar y pie ¿No tienes una cuenta? Solicitar acceso).

Está hecho como componente standalone, con Bootstrap 5, Signals y Reactive Forms.

1. src/app/components/auth/login-page/login-page.ts
Como tu UsuarioService todavía no tiene un método de login, te dejo la lógica preparada con estados de carga y error, y una función onSubmit() que redirige a /usuarios (lista para conectar a tu futuro AuthService cuando tengas el endpoint en Spring Boot).

TypeScript
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './login-page.html',
  styleUrl: './login-page.css',
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);

  readonly mostrarPassword = signal(false);
  readonly cargando = signal(false);
  readonly errorLogin = signal<string | null>(null);

  readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(4)]],
    recordar: [false],
  });

  togglePassword(): void {
    this.mostrarPassword.update((v) => !v);
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.cargando.set(true);
    this.errorLogin.set(null);

    const { email, password, recordar } = this.loginForm.getRawValue();

    // TODO: Sustituir por la llamada real a tu AuthService cuando tengas el endpoint /auth/login
    // this.authService.login({ email, password }, recordar).subscribe({ ... })
    console.log('Credenciales enviadas:', { email, password, recordar });

    setTimeout(() => {
      this.cargando.set(false);
      this.router.navigate(['/usuarios']);
    }, 600);
  }
}
2. src/app/components/auth/login-page/login-page.html
HTML
<div class="login-wrapper d-flex align-items-center justify-content-center min-vh-100 p-3">
  <div class="card login-card border-0 rounded-4 shadow-sm w-100">
    <div class="card-body p-4 p-sm-5">
      <!-- Cabecera: Logo OpoBase -->
      <div class="d-flex align-items-center justify-content-center gap-2 mb-3">
        <div
          class="brand-logo rounded-3 d-flex align-items-center justify-content-center text-white fw-bold"
        >
          O
        </div>
        <span class="fw-bold text-dark fs-6">OpoBase</span>
      </div>

      <!-- Título y subtítulo -->
      <h1 class="text-center fw-bold text-dark mb-2 login-title">Iniciar sesión</h1>
      <p class="text-center text-secondary small mb-4 px-2">
        Accede a tu espacio para gestionar tus oposiciones y etiquetas.
      </p>

      <!-- Alerta de error -->
      @if (errorLogin()) {
        <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3" role="alert">
          {{ errorLogin() }}
        </div>
      }

      <!-- Formulario -->
      <form [formGroup]="loginForm" (ngSubmit)="onSubmit()" novalidate>
        <!-- Correo electrónico -->
        <div class="mb-3">
          <label for="email" class="form-label small fw-semibold text-dark mb-1">
            Correo electrónico
          </label>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <!-- Icono sobre (SVG inline para no depender de Bootstrap Icons) -->
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect width="20" height="16" x="2" y="4" rx="2" />
                <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
              </svg>
            </span>
            <input
              id="email"
              type="email"
              formControlName="email"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="nombre@ejemplo.com"
              autocomplete="email"
            />
          </div>
          @if (loginForm.controls.email.touched && loginForm.controls.email.invalid) {
            <div class="text-danger x-small mt-1">Introduce un correo electrónico válido.</div>
          }
        </div>

        <!-- Contraseña -->
        <div class="mb-3">
          <div class="d-flex align-items-center justify-content-between mb-1">
            <label for="password" class="form-label small fw-semibold text-dark mb-0">
              Contraseña
            </label>
            <a
              href="javascript:void(0)"
              class="text-decoration-none fw-semibold forgot-link x-small"
            >
              ¿Olvidaste tu contraseña?
            </a>
          </div>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <!-- Icono candado -->
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect width="18" height="11" x="3" y="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
            </span>
            <input
              id="password"
              [type]="mostrarPassword() ? 'text' : 'password'"
              formControlName="password"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="Introduce tu contraseña"
              autocomplete="current-password"
            />
            <button
              type="button"
              class="btn btn-link text-secondary border-0 shadow-none pe-3 ps-2"
              (click)="togglePassword()"
              [attr.aria-label]="mostrarPassword() ? 'Ocultar contraseña' : 'Mostrar contraseña'"
            >
              @if (mostrarPassword()) {
                <!-- Ojo tachado -->
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" />
                  <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68" />
                  <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61" />
                  <line x1="2" x2="22" y1="2" y2="22" />
                </svg>
              } @else {
                <!-- Ojo abierto -->
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              }
            </button>
          </div>
          @if (loginForm.controls.password.touched && loginForm.controls.password.invalid) {
            <div class="text-danger x-small mt-1">La contraseña debe tener al menos 4 caracteres.</div>
          }
        </div>

        <!-- Recordar mi sesión -->
        <div class="form-check mb-4">
          <input
            id="recordar"
            type="checkbox"
            formControlName="recordar"
            class="form-check-input shadow-none"
          />
          <label for="recordar" class="form-check-label small text-dark">
            Recordar mi sesión
          </label>
        </div>

        <!-- Botón Entrar -->
        <button
          type="submit"
          class="btn btn-login w-100 text-white fw-semibold py-2 rounded-3"
          [disabled]="cargando()"
        >
          @if (cargando()) {
            <span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
            Entrando...
          } @else {
            Entrar
          }
        </button>
      </form>

      <!-- Separador inferior -->
      <hr class="my-4 opacity-10" />

      <!-- Pie -->
      <p class="text-center text-secondary small mb-0">
        ¿No tienes una cuenta?
        <a
          href="javascript:void(0)"
          class="text-decoration-none fw-semibold forgot-link ms-1"
        >
          Solicitar acceso
        </a>
      </p>
    </div>
  </div>
</div>
3. src/app/components/auth/login-page/login-page.css
CSS
.login-wrapper {
  background-color: #f8fafc;
}

.login-card {
  max-width: 420px;
  border: 1px solid #eef2f6 !important;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.05) !important;
}

.brand-logo {
  width: 34px;
  height: 34px;
  background-color: #2563eb;
  font-size: 1rem;
}

.login-title {
  font-size: 1.75rem;
  letter-spacing: -0.02em;
}

.custom-input-group {
  border-color: #cbd5e1 !important;
  background-color: #ffffff;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.custom-input-group:focus-within {
  border-color: #2563eb !important;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
}

.custom-input-group .form-control {
  font-size: 0.9rem;
}

.custom-input-group .form-control::placeholder {
  color: #94a3b8;
}

.btn-login {
  background-color: #2563eb;
  border-color: #2563eb;
  font-size: 0.95rem;
  transition: background-color 0.15s ease;
}

.btn-login:hover:not(:disabled) {
  background-color: #1d4ed8;
  border-color: #1d4ed8;
}

.forgot-link {
  color: #2563eb;
}

.forgot-link:hover {
  color: #1d4ed8;
}

.x-small {
  font-size: 0.78rem;
}
4. Cómo añadirlo a tu app.routes.ts
Añade la ruta login en tu archivo de rutas (también aprovecho para quitar el test/nuevo que tenías duplicado):

TypeScript
import { LoginPage } from './components/auth/login-page/login-page';

export const routes: Routes = [
    { path: 'login', component: LoginPage },
    { path: '', redirectTo: 'login', pathMatch: 'full' }, // o déjalo en 'usuarios' si aún no activas login
    { path: 'usuarios', component: UsuarioPage },
    // ... resto de tus rutas
    { path: '**', redirectTo: 'usuarios' },
];
Si en tu app.html tienes el <app-navbar /> fijo al lado del <router-outlet /> y quieres que no aparezca la barra lateral en /login, solo avísame y te paso las 4 líneas para ocultarla en esa ruta.

<div class="d-flex min-vh-100">



<app-navbar></app-navbar>

<div class="flex-grow-1">

<router-outlet></router-outlet>

</div>



</div>



<app-notificaciones></app-notificaciones>

Para que <app-navbar></app-navbar> no aparezca en /login y sí en el resto de tus páginas, solo tienes que detectar la ruta actual en app.ts (usando un signal y NavigationEnd de Router) y envolver el navbar con @if.

1. Actualiza app.html
HTML
<div class="d-flex min-vh-100">
  @if (mostrarNavbar()) {
    <app-navbar></app-navbar>
  }
  <div class="flex-grow-1 min-w-0">
    <router-outlet></router-outlet>
  </div>
</div>

<app-notificaciones></app-notificaciones>
2. Añade esta lógica en app.ts
TypeScript
import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { Navbar } from './components/navbar/navbar'; // ajusta la ruta si es distinta
import { Notificaciones } from './components/notificaciones/notificaciones'; // ajusta la ruta

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, Navbar, Notificaciones],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly router = inject(Router);
  readonly mostrarNavbar = signal(true);

  constructor() {
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        const url = event.urlAfterRedirects;
        this.mostrarNavbar.set(!url.startsWith('/login'));
      });
  }
}
Con esto:

En /login, la pantalla ocupa todo el ancho sin barra lateral.

Al iniciar sesión y redirigir a /usuarios (o navegar a /etiquetas, /test, etc.), el <app-navbar> vuelve a mostrarse automáticamente.

<app-notificaciones> sigue visible en toda la app para poder mostrar avisos o errores incluso en el login.

Hecho. Falta por hacer algo con el login?

A nivel visual y de navegación básica ya tienes el login listo, pero para que sea funcional de verdad con Spring Boot + JWT todavía te faltan 5 piezas clave:

Endpoint de login en Spring Boot (POST /auth/login):
Un controlador que reciba { email, password }, valide con AuthenticationManager y devuelva el token JWT usando tu JwtAccessTokenService (junto con el usuario si lo necesitas).
Además, si quieres autenticar con los usuarios de tu base de datos (admin@salesianos.edu, etc.), recuerda cambiar tu InMemoryUserDetailsManager por un CustomUserDetailsService que consulte UsuarioRepository.

AuthService en Angular:
Un servicio que haga el POST a ${environment.apiUrl}/auth/login, guarde el token JWT (localStorage si marcó Recordar mi sesión o sessionStorage si no) y exponga métodos como getToken(), isAuthenticated() y logout().

Conectar onSubmit() en LoginPage:
Sustituir el setTimeout(...) simulado por la llamada real a this.authService.login(...) y mostrar en errorLogin() el mensaje real si el backend devuelve 401 Unauthorized.

HttpInterceptor para JWT (y registrarlo en app.config.ts):
Un interceptor que añada automáticamente la cabecera Authorization: Bearer <token> a todas las peticiones hacia tu API para que Spring Security deje de devolverte errores 403.

Guard de rutas (authGuard) y botón de cerrar sesión:

Un authGuard en app.routes.ts para proteger /usuarios, /etiquetas, /test, etc. (si no hay token, redirige a /login).

Un botón de Cerrar sesión en tu Navbar que borre el token y mande al usuario de vuelta a /login.

Cuando quieras, pásame tu AuthController (si ya lo tienes) o dime por cuál de estos puntos empezamos.

Tengo un endpoint en sring, vamos con lo de angular

¡Genial! Para conectar tu login de Angular con tu endpoint de Spring Boot siguiendo exactamente tu arquitectura (componentes standalone, inject(), Signals y environment.apiUrl), solo necesitas crear 3 piezas y conectar LoginPage.

1. Servicio de Autenticación (src/app/services/auth.service.ts)
Este servicio hace el POST a tu endpoint de login, guarda el token JWT en localStorage (si marcó Recordar mi sesión) o sessionStorage (si no) y expone el estado de sesión.

(Asegúrate de ajustar apiUrl y los nombres de las propiedades de LoginRequest / LoginResponse si en tu endpoint de Spring usas username o accessToken en lugar de email o token).

TypeScript
import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  // Si tu backend devuelve más campos (id, nombre, rol...), añádelos aquí
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly apiUrl = `${environment.apiUrl}/auth`;
  private readonly TOKEN_KEY = 'jwt_token';

  readonly isAuthenticated = signal<boolean>(this.hasToken());

  login(credentials: LoginRequest, recordar = false): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap((response) => {
        if (response.token) {
          this.saveToken(response.token, recordar);
          this.isAuthenticated.set(true);
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    sessionStorage.removeItem(this.TOKEN_KEY);
    this.isAuthenticated.set(false);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY) ?? sessionStorage.getItem(this.TOKEN_KEY);
  }

  private saveToken(token: string, recordar: boolean): void {
    localStorage.removeItem(this.TOKEN_KEY);
    sessionStorage.removeItem(this.TOKEN_KEY);
    if (recordar) {
      localStorage.setItem(this.TOKEN_KEY, token);
    } else {
      sessionStorage.setItem(this.TOKEN_KEY, token);
    }
  }

  private hasToken(): boolean {
    return !!this.getToken();
  }
}
2. Interceptor JWT (src/app/interceptors/jwt.interceptor.ts)
Adjunta automáticamente la cabecera Authorization: Bearer <token> a todas las peticiones hacia tu API de Spring Boot para evitar los errores 403:

TypeScript
import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const token = authService.getToken();

  // No adjuntar token en la propia petición de login
  if (!token || req.url.includes('/auth/login')) {
    return next(req);
  }

  const authReq = req.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`,
    },
  });

  return next(authReq);
};
Y regístralo en tu src/app/app.config.ts dentro de provideHttpClient(...):

TypeScript
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';
import { jwtInterceptor } from './interceptors/jwt.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([jwtInterceptor])),
  ],
};
3. Conecta onSubmit() en login-page.ts
Inyecta AuthService y sustituye el setTimeout(...) simulado por la llamada real:

TypeScript
// Añade el import y la inyección:
private readonly authService = inject(AuthService);

onSubmit(): void {
  if (this.loginForm.invalid) {
    this.loginForm.markAllAsTouched();
    return;
  }

  this.cargando.set(true);
  this.errorLogin.set(null);

  const { email, password, recordar } = this.loginForm.getRawValue();

  this.authService.login({ email, password }, recordar).subscribe({
    next: () => {
      this.cargando.set(false);
      this.router.navigate(['/usuarios']);
    },
    error: (err) => {
      this.cargando.set(false);
      if (err.status === 401 || err.status === 403) {
        this.errorLogin.set('Correo o contraseña incorrectos.');
      } else {
        this.errorLogin.set('No se pudo conectar con el servidor.');
      }
    },
  });
}
4. Guard de rutas (Opcional pero recomendado: src/app/guards/auth.guard.ts)
Si quieres que nadie pueda entrar a /usuarios, /etiquetas, /test, etc. sin haber iniciado sesión:

TypeScript
import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true;
  }

  return router.createUrlTree(['/login']);
};
Y en app.routes.ts añades canActivate: [authGuard] a las rutas privadas (dejando /login sin guard).

Si tu endpoint de Spring usa nombres de campo distintos (por ejemplo username en vez de email, o devuelve el token bajo otro nombre en el JSON), pásamelos y lo ajustamos al instante.

dame el login-page completo

Aquí tienes los tres archivos completos de login-page ya conectados con AuthService, con Bootstrap 5, Signals y Reactive Forms, siguiendo el diseño exacto de la captura (OpoBase · Iniciar sesión).

1. src/app/components/auth/login-page/login-page.ts
TypeScript
import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './login-page.html',
  styleUrl: './login-page.css',
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  readonly mostrarPassword = signal(false);
  readonly cargando = signal(false);
  readonly errorLogin = signal<string | null>(null);

  readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(4)]],
    recordar: [false],
  });

  togglePassword(): void {
    this.mostrarPassword.update((v) => !v);
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.cargando.set(true);
    this.errorLogin.set(null);

    const { email, password, recordar } = this.loginForm.getRawValue();

    this.authService.login({ email, password }, recordar).subscribe({
      next: () => {
        this.cargando.set(false);
        this.router.navigate(['/usuarios']);
      },
      error: (err) => {
        this.cargando.set(false);
        if (err.status === 401 || err.status === 403) {
          this.errorLogin.set('Correo o contraseña incorrectos.');
        } else {
          this.errorLogin.set('No se pudo conectar con el servidor.');
        }
      },
    });
  }
}
2. src/app/components/auth/login-page/login-page.html
HTML
<div class="login-wrapper d-flex align-items-center justify-content-center min-vh-100 p-3">
  <div class="card login-card border-0 rounded-4 shadow-sm w-100">
    <div class="card-body p-4 p-sm-5">
      <!-- Cabecera: Logo OpoBase -->
      <div class="d-flex align-items-center justify-content-center gap-2 mb-3">
        <div
          class="brand-logo rounded-3 d-flex align-items-center justify-content-center text-white fw-bold"
        >
          O
        </div>
        <span class="fw-bold text-dark fs-6">OpoBase</span>
      </div>

      <!-- Título y subtítulo -->
      <h1 class="text-center fw-bold text-dark mb-2 login-title">Iniciar sesión</h1>
      <p class="text-center text-secondary small mb-4 px-2">
        Accede a tu espacio para gestionar tus oposiciones y etiquetas.
      </p>

      <!-- Alerta de error -->
      @if (errorLogin()) {
        <div class="alert alert-danger py-2 px-3 small rounded-3 mb-3" role="alert">
          {{ errorLogin() }}
        </div>
      }

      <!-- Formulario -->
      <form [formGroup]="loginForm" (ngSubmit)="onSubmit()" novalidate>
        <!-- Correo electrónico -->
        <div class="mb-3">
          <label for="email" class="form-label small fw-semibold text-dark mb-1">
            Correo electrónico
          </label>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect width="20" height="16" x="2" y="4" rx="2" />
                <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
              </svg>
            </span>
            <input
              id="email"
              type="email"
              formControlName="email"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="nombre@ejemplo.com"
              autocomplete="email"
            />
          </div>
          @if (loginForm.controls.email.touched && loginForm.controls.email.invalid) {
            <div class="text-danger x-small mt-1">Introduce un correo electrónico válido.</div>
          }
        </div>

        <!-- Contraseña -->
        <div class="mb-3">
          <div class="d-flex align-items-center justify-content-between mb-1">
            <label for="password" class="form-label small fw-semibold text-dark mb-0">
              Contraseña
            </label>
            <a
              href="javascript:void(0)"
              class="text-decoration-none fw-semibold forgot-link x-small"
            >
              ¿Olvidaste tu contraseña?
            </a>
          </div>
          <div class="input-group custom-input-group rounded-3 border">
            <span class="input-group-text bg-transparent border-0 text-secondary pe-1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                <rect width="18" height="11" x="3" y="11" rx="2" ry="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
            </span>
            <input
              id="password"
              [type]="mostrarPassword() ? 'text' : 'password'"
              formControlName="password"
              class="form-control border-0 shadow-none bg-transparent ps-2 py-2"
              placeholder="Introduce tu contraseña"
              autocomplete="current-password"
            />
            <button
              type="button"
              class="btn btn-link text-secondary border-0 shadow-none pe-3 ps-2"
              (click)="togglePassword()"
              [attr.aria-label]="mostrarPassword() ? 'Ocultar contraseña' : 'Mostrar contraseña'"
            >
              @if (mostrarPassword()) {
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" />
                  <path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68" />
                  <path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61" />
                  <line x1="2" x2="22" y1="2" y2="22" />
                </svg>
              } @else {
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              }
            </button>
          </div>
          @if (loginForm.controls.password.touched && loginForm.controls.password.invalid) {
            <div class="text-danger x-small mt-1">La contraseña debe tener al menos 4 caracteres.</div>
          }
        </div>

        <!-- Recordar mi sesión -->
        <div class="form-check mb-4">
          <input
            id="recordar"
            type="checkbox"
            formControlName="recordar"
            class="form-check-input shadow-none"
          />
          <label for="recordar" class="form-check-label small text-dark">
            Recordar mi sesión
          </label>
        </div>

        <!-- Botón Entrar -->
        <button
          type="submit"
          class="btn btn-login w-100 text-white fw-semibold py-2 rounded-3"
          [disabled]="cargando()"
        >
          @if (cargando()) {
            <span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>
            Entrando...
          } @else {
            Entrar
          }
        </button>
      </form>

      <!-- Separador inferior -->
      <hr class="my-4 opacity-10" />

      <!-- Pie -->
      <p class="text-center text-secondary small mb-0">
        ¿No tienes una cuenta?
        <a
          href="javascript:void(0)"
          class="text-decoration-none fw-semibold forgot-link ms-1"
        >
          Solicitar acceso
        </a>
      </p>
    </div>
  </div>
</div>
3. src/app/components/auth/login-page/login-page.css
CSS
.login-wrapper {
  background-color: #f8fafc;
}

.login-card {
  max-width: 420px;
  border: 1px solid #eef2f6 !important;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.05) !important;
}

.brand-logo {
  width: 34px;
  height: 34px;
  background-color: #2563eb;
  font-size: 1rem;
}

.login-title {
  font-size: 1.75rem;
  letter-spacing: -0.02em;
}

.custom-input-group {
  border-color: #cbd5e1 !important;
  background-color: #ffffff;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.custom-input-group:focus-within {
  border-color: #2563eb !important;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
}

.custom-input-group .form-control {
  font-size: 0.9rem;
}

.custom-input-group .form-control::placeholder {
  color: #94a3b8;
}

.btn-login {
  background-color: #2563eb;
  border-color: #2563eb;
  font-size: 0.95rem;
  transition: background-color 0.15s ease;
}

.btn-login:hover:not(:disabled) {
  background-color: #1d4ed8;
  border-color: #1d4ed8;
}

.forgot-link {
  color: #2563eb;
}

.forgot-link:hover {
  color: #1d4ed8;
}

.x-small {
  font-size: 0.78rem;
}
Devuelveme app.routes tras haber implementado el guard

Aquí tienes tu app.routes.ts actualizado con la ruta /login pública y el authGuard protegiendo todas las demás rutas (además de quitar el duplicado de test/nuevo):

TypeScript
import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { LoginPage } from './components/auth/login-page/login-page';
import { UsuarioPage } from './components/usuario/usuario-page/usuario-page';
import { EtiquetaPage } from './components/etiqueta/etiquetas-page/etiquetas-page';
import { NuevaEtiquetaComponent } from './components/etiqueta/nueva-etiqueta/nueva-etiqueta';
import { TestsPage } from './components/test/tests-page/tests-page';
import { TestForm } from './components/test/test-form/test-form';
import { PanelEstadisticasPage } from './components/realizaciones/panel-estadisticas-page/panel-estadisticas-page';
import { ExamenPage } from './components/realizaciones/examen-page/examen-page';
import { TestDetailPage } from './components/test/test-detail-page/test-detail-page';

export const routes: Routes = [
    { path: 'login', component: LoginPage },
    { path: '', redirectTo: 'usuarios', pathMatch: 'full' },
    {
        path: 'usuarios',
        component: UsuarioPage,
        canActivate: [authGuard],
    },
    {
        path: 'etiquetas',
        component: EtiquetaPage,
        canActivate: [authGuard],
    },
    {
        path: 'etiquetas/nueva',
        component: NuevaEtiquetaComponent,
        canActivate: [authGuard],
    },
    {
        path: 'test',
        component: TestsPage,
        canActivate: [authGuard],
    },
    {
        path: 'test/nuevo',
        component: TestForm,
        canActivate: [authGuard],
    },
    {
        path: 'test/:id',
        component: TestDetailPage,
        canActivate: [authGuard],
    },
    {
        path: 'realizaciones',
        component: PanelEstadisticasPage,
        canActivate: [authGuard],
    },
    {
        path: 'examen/:testId',
        component: ExamenPage,
        canActivate: [authGuard],
    },
    {
        path: 'preguntas/nueva',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/pregunta/pregunta-form/pregunta-form').then((m) => m.PreguntaForm),
    },
    {
        path: 'preguntas/:id/editar',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/pregunta/pregunta-editar/pregunta-editar').then((m) => m.PreguntaEditar),
    },
    {
        path: 'preguntas/:id',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/pregunta/pregunta-detalle/pregunta-detalle').then((m) => m.PreguntaDetalle),
    },
    {
        path: 'preguntas',
        canActivate: [authGuard],
        loadComponent: () =>
            import('./components/pregunta/preguntas-page/preguntas-page').then((m) => m.PreguntasPage),
    },
    { path: '**', redirectTo: 'usuarios' },
];
Con esta configuración, si un usuario sin token intenta acceder a / o a cualquier ruta protegida, el authGuard lo redirigirá automáticamente a /login.

De vuelta a Spring Boot, he creado dos usuarios en un dataseed. Al ejecutar encuentro este error java.lang.IllegalStateException: No existe el usuario administrador

at com.salesianos.dam.oposiciones.DataSeed.lambda$cargarPreguntas$0(DataSeed.java:85) ~[classes/:na]

at java.base/java.util.Optional.orElseThrow(Optional.java:403) ~[na:na]

at com.salesianos.dam.oposiciones.DataSeed.cargarPreguntas(DataSeed.java:85) ~[classes/:na]

at com.salesianos.dam.oposiciones.DataSeed.run(DataSeed.java:38) ~[classes/:na]

at org.springframework.boot.SpringApplication.lambda$callRunner$1(SpringApplication.java:781) ~[spring-boot-4.2.0.jar:4.2.0]

at org.springframework.util.function.ThrowingConsumer$1.acceptWithException(ThrowingConsumer.java:82) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.util.function.ThrowingConsumer.accept(ThrowingConsumer.java:60) ~[spring-core-7.1.0.jar:7.1.0]

at org.springframework.util.function.ThrowingConsumer$1.accept(ThrowingConsumer.java:86) ~[spring-core-7.1.0.jar:7.1.0]

Ese error es muy directo y ocurre en DataSeed.java línea 85 (cargarPreguntas), justo cuando intenta recuperar el usuario administrador de la base de datos y no lo encuentra:

Plaintext
java.lang.IllegalStateException: No existe el usuario administrador
    at com.salesianos.dam.oposiciones.DataSeed.lambda$cargarPreguntas$0(DataSeed.java:85)
    at java.base/java.util.Optional.orElseThrow(Optional.java:403)
    at com.salesianos.dam.oposiciones.DataSeed.cargarPreguntas(DataSeed.java:85)
    at com.salesianos.dam.oposiciones.DataSeed.run(DataSeed.java:38)
Como en el método cargarPreguntas haces un .orElseThrow(() -> new IllegalStateException("No existe el usuario administrador")), hay 3 causas posibles por las que ese Optional llega vacío:

El email que buscas en cargarPreguntas no coincide con el que guardaste en cargarUsuarios.
Por ejemplo, si en cargarUsuarios creaste el admin con admin@salesianos.edu pero en cargarPreguntas buscas admin@oposiciones.com (o con alguna mayúscula/espacio diferente), findByEmail(...) devolverá Optional.empty().

Los usuarios se guardaron con otro rol o sin cargarUsuarios() ejecutándose antes.
Si cargarPreguntas busca por findByRol(Rol.ADMIN) y tus dos usuarios nuevos tienen Rol.USER, o si en run() llamaste a cargarPreguntas() antes que a cargarUsuarios(), no encontrará al administrador.

La base de datos no estaba vacía (count() > 0) si usas persistencia.
Si estás usando una base de datos que guarda datos entre reinicios (como PostgreSQL o H2 en archivo) y en cargarUsuarios tienes if (usuarioRepository.count() == 0), al haber ya otros usuarios creados, no volverá a insertar al administrador. (En H2 en memoria con create-drop esto no suele pasar).

Cómo solucionarlo paso a paso
Abre DataSeed.java y ve a la línea 85 (dentro de cargarPreguntas).

Compara el criterio de búsqueda con el usuario que creaste:

Si buscas por email (usuarioRepository.findByEmail("...")), asegúrate de que la cadena es idéntica al .email("...") que pusiste al crear el usuario administrador.

Si buscas por rol (usuarioRepository.findFirstByRol(Rol.ADMIN) o similar), asegúrate de que uno de los dos usuarios que creaste tenga .rol(Rol.ADMIN).

Verifica el orden en run(String... args):

Java
@Override
public void run(String... args) {
    cargarUsuarios();   // ← Primero los usuarios
    cargarEtiquetas();
    cargarPreguntas();  // ← Después las preguntas
}
Forma más limpia y segura (evitar volver a buscar en BD):
En lugar de hacer findByEmail(...) en cargarPreguntas(), haz que cargarUsuarios() devuelva el usuario administrador recién guardado y pásalo como parámetro:

Java
Usuario admin = cargarUsuarios();
cargarPreguntas(admin);
Si quieres que te señale la línea exacta a cambiar, pégame los métodos cargarUsuarios() y cargarPreguntas() de tu DataSeed.java.

Solucionado, Spring Ejecuta. Al iniciar sesion encuentro este error login CORS error fetch login-page.ts:44

El error login CORS error fetch login-page.ts:44 ocurre porque el navegador bloquea la petición POST http://localhost:8080/auth/login hecha desde Angular (http://localhost:4200) al no recibir las cabeceras CORS permitidas desde Spring Security.

Como el controlador LoginController (o AuthController) es una ruta distinta a /etiquetas, aunque tengas @CrossOrigin en algún controlador, las peticiones preflight (OPTIONS) y las respuestas de Spring Security se ejecutan antes de llegar al controlador.

Para solucionarlo definitivamente en todo el backend:

Paso 1: Asegúrate de tener .cors(Customizer.withDefaults()) y OPTIONS permitido en tu SecurityConfig
En tu clase de configuración de Spring Security:

Java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/auth/**", "/error").permitAll()
                    .anyRequest().authenticated()
            )
            // .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
}
Paso 2: Añade el bean global CorsConfigurationSource en esa misma clase
Java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:4200"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
Paso 3: Comprueba la URL de tu LoginController
Asegúrate de que en Spring Boot el endpoint de login sea exactamente /auth/login (que es al que llama this.authService.login(...) desde login-page.ts). Si en tu LoginController usas otra ruta (por ejemplo @PostMapping("/login") sin /auth), añade esa misma ruta en .requestMatchers(...) del Paso 1 y actualiza apiUrl en auth.service.ts.

Paso 4: Reinicia Spring Boot
Guarda los cambios, reinicia OposicionesApplication y vuelve a probar el login en Angular (http://localhost:4200/login). La petición POST ya no dará error de CORS.

package com.salesianos.dam.oposiciones.seguridad;



import com.salesianos.dam.oposiciones.repo.UsuarioRepository;

import com.salesianos.dam.oposiciones.seguridad.error.JwtAccessDeniedHandler;

import com.salesianos.dam.oposiciones.seguridad.error.JwtAuthenticationEntryPoint;

import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.config.Customizer;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.User;

import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;

import org.springframework.web.cors.CorsConfigurationSource;

import org.springframework.web.cors.UrlBasedCorsConfigurationSource;



import java.util.List;





@Configuration

@EnableWebSecurity

@RequiredArgsConstructor

public class SecurityConfig {



private final JwtAuthenticationFilter jwtAuthenticationFilter;

private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;





@Bean

public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

http

.csrf(csrf -> csrf.disable()) // Desactivado para simplificar peticiones de prueba

.sessionManagement(session ->

session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

.formLogin(AbstractHttpConfigurer::disable)

.logout(AbstractHttpConfigurer::disable)

.httpBasic(AbstractHttpConfigurer::disable)

.authorizeHttpRequests(auth -> auth

.requestMatchers("/error").permitAll()

.requestMatchers(HttpMethod.POST, "/auth/login").permitAll()

.requestMatchers("/api/jwt/**").permitAll()

.requestMatchers(HttpMethod.POST, "/api/producto").hasRole("ADMIN")

.anyRequest().authenticated()

)

.exceptionHandling(excep ->

excep

.authenticationEntryPoint(jwtAuthenticationEntryPoint)

.accessDeniedHandler(jwtAccessDeniedHandler)

)

.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);



return http.build();

}



@Bean

public AuthenticationManager authenticationManager(AuthenticationConfiguration config) {

return config.getAuthenticationManager();

}



}

En tu SecurityConfig tienes los imports de CorsConfiguration, CorsConfigurationSource, UrlBasedCorsConfigurationSource y Customizer, pero no los estás usando dentro de securityFilterChain ni has definido el @Bean de corsConfigurationSource().

Además, te faltaba permitir las peticiones preflight (HttpMethod.OPTIONS), que son las que envía el navegador antes del POST /auth/login.

Aquí tienes tu SecurityConfig.java completo y corregido:

Java
package com.salesianos.dam.oposiciones.seguridad;

import com.salesianos.dam.oposiciones.seguridad.error.JwtAccessDeniedHandler;
import com.salesianos.dam.oposiciones.seguridad.error.JwtAuthenticationEntryPoint;
import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults()) // <-- 1. Activar CORS en Spring Security
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // <-- 2. Permitir preflight OPTIONS
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers("/api/jwt/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/producto").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(excep ->
                        excep
                                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                                .accessDeniedHandler(jwtAccessDeniedHandler)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 3. Definir la configuración global de CORS para Angular
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
Qué se ha añadido exactamente:
.cors(Customizer.withDefaults()) dentro de securityFilterChain para que Spring Security aplique las reglas CORS antes de bloquear nada.

.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() para que las peticiones de verificación previa del navegador (OPTIONS) no devuelvan 401/403.

El @Bean CorsConfigurationSource permitiendo peticiones desde http://localhost:4200 con todos los métodos (GET, POST, PUT, PATCH, DELETE, OPTIONS) y cabeceras (*, incluyendo Authorization).

Guarda el archivo, reinicia Spring Boot y vuelve a probar el inicio de sesión en Angular.

Ahora el error es de credenciales no válidas. Estos son los datos de mi dataseed Usuario.builder()

.nombre("Administrador")

.email("admin@admin.com")

.password(passwordEncoder.encode("Admin123!"))

.rol(Rol.ADMIN)

.activo(true)

.build(),

Usuario.builder()

.nombre("Usuario")

.email("user@user.com")

.password(passwordEncoder.encode("User123"))

.rol(Rol.USER)

.activo(true)

.build(),

Si te da credenciales no válidas al intentar entrar con admin@admin.com / Admin123! o user@user.com / User123, el motivo más probable es que Spring Security sigue usando tu ConfigUserDetailsService en memoria que vimos antes:

Java
UserDetails usuarioEstandar = User.builder()
        .username("user")
        .password(passwordEncoder.encode("user123"))
        .roles("USER")
        .build();

UserDetails usuarioAdmin = User.builder()
        .username("admin")
        .password(passwordEncoder.encode("admin123"))
        .roles("USER", "ADMIN")
        .build();

return new InMemoryUserDetailsManager(usuarioEstandar, usuarioAdmin);
Ese InMemoryUserDetailsManager ignora por completo tu base de datos H2 (y por tanto los usuarios que creaste en DataSeed), y solo acepta user / user123 y admin / admin123.

Cómo solucionarlo paso a paso
Sustituye el contenido de ConfigUserDetailsService (o bórralo y crea un CustomUserDetailsService con @Service) para que cargue los usuarios desde tu UsuarioRepository:

Java
package com.salesianos.dam.oposiciones.seguridad;

import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return usuarioRepository.findByEmail(email)
                .map(usuario -> User.builder()
                        .username(usuario.getEmail())
                        .password(usuario.getPassword())
                        .roles(usuario.getRol().name())
                        .disabled(!usuario.isActivo())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
    }
}
(Si dejas esta clase nueva, recuerda borrar ConfigUserDetailsService o quitarle el @Bean, porque si hay dos beans de tipo UserDetailsService Spring Boot fallará al arrancar por ambigüedad).

Asegúrate de tener findByEmail en UsuarioRepository:

Java
Optional<Usuario> findByEmail(String email);
Comprueba qué campo envía tu LoginController / AuthService:

En Angular estamos enviando { email, password }.

Asegúrate de que tu DTO de login en Spring Boot también tenga los campos email y password (no username), porque si espera username llegará null y también fallará la autenticación.

Reinicia Spring Boot y prueba de nuevo en Angular con admin@admin.com / Admin123! o user@user.com / User123.

Dime como utilizar mi anterior user DetailsService

Si prefieres seguir usando tu ConfigUserDetailsService anterior (InMemoryUserDetailsManager), puedes hacerlo sin tocar la base de datos ni crear CustomUserDetailsService. Solo tienes que ajustar dos cosas: las credenciales en tu ConfigUserDetailsService y el formato del login.

Opción 1: Usar tus usuarios de prueba en memoria tal cual están
Tu ConfigUserDetailsService ya está funcionando en Spring Security, así que en el formulario de Angular solo tienes que iniciar sesión con:

Admin: admin / admin123

User: user / user123

(Importante: en login-page.ts tienes Validators.email en el campo email. Si vas a escribir admin sin @, quita temporalmente Validators.email en login-page.ts para que el formulario te deje pulsar Entrar).

Opción 2: Mantener ConfigUserDetailsService, pero con los correos de tu DataSeed
Si no quieres quitar Validators.email en Angular y quieres usar los mismos correos/contraseñas que pusiste en tu DataSeed, simplemente cambia los valores dentro de ConfigUserDetailsService:

Java
package com.salesianos.dam.oposiciones.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class ConfigUserDetailsService {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails usuarioEstandar = User.builder()
                .username("user@user.com")
                .password(passwordEncoder.encode("User123"))
                .roles("USER")
                .build();

        UserDetails usuarioAdmin = User.builder()
                .username("admin@admin.com")
                .password(passwordEncoder.encode("Admin123!"))
                .roles("USER", "ADMIN")
                .build();

        return new InMemoryUserDetailsManager(usuarioEstandar, usuarioAdmin);
    }
}
Checklist rápido para que no vuelva a fallar:
Asegúrate de que en tu SecurityConfig o proyecto no haya otro @Service que implemente UserDetailsService (solo debe existir este @Bean).

Comprueba que ConfigUserDetailsService esté dentro de com.salesianos.dam.oposiciones.seguridad (no en com.salesianostriana.dam.jwt.security).

Guarda, reinicia Spring Boot y prueba a iniciar sesión desde Angular con admin@admin.com / Admin123! (o user@user.com / User123).

quiero tener en mi clase actual unicamente los usuarios de ldataseed

Para que tu clase ConfigUserDetailsService cargue únicamente los usuarios que creaste en tu DataSeed (y que estén guardados en la base de datos H2), tienes que sustituir el InMemoryUserDetailsManager por un UserDetailsService que consulte UsuarioRepository.

Así queda tu clase limpia y conectada directamente a los datos del DataSeed:

Java
package com.salesianos.dam.oposiciones.seguridad;

import com.salesianos.dam.oposiciones.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Configuration
@RequiredArgsConstructor
public class ConfigUserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Bean
    public UserDetailsService userDetailsService() {
        return email -> usuarioRepository.findByEmail(email)
                .map(usuario -> User.builder()
                        .username(usuario.getEmail())
                        .password(usuario.getPassword())
                        .roles(usuario.getRol().name())
                        .disabled(!usuario.isActivo())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));
    }
}
Pasos para que funcione a la primera:
En UsuarioRepository, asegúrate de tener declarado este método:

Java
Optional<Usuario> findByEmail(String email);
En ConfigUserDetailsService, comprueba que está en el paquete com.salesianos.dam.oposiciones.seguridad (no en com.salesianostriana...) y que no tienes otro bean UserDetailsService duplicado.

Reinicia Spring Boot. Al intentar iniciar sesión desde Angular, ya solo serán válidos los usuarios del DataSeed:

admin@admin.com / Admin123!

user@user.com / User123

me dio 401 {email: "user@user.com", password: "User123"}

email

:

"user@user.com"

password

:

"User123"

Un 401 Unauthorized al enviar { email: "user@user.com", password: "User123" } significa que la petición sí llegó a Spring Boot (ya no hay CORS), pero Spring Security rechazó la autenticación y saltó tu JwtAuthenticationEntryPoint.

Para saber exactamente por qué está rechazando a user@user.com, revisa estas 3 causas en orden:

1. El DTO de tu LoginController en Spring Boot espera otro nombre de campo
En Angular estás enviando:

JSON

Tree

Código
{ "email": "user@user.com", "password": "User123" }
Si en tu LoginController (o su record LoginRequest) el campo se llama username en vez de email, Jackson lo deserializará como null y el AuthenticationManager devolverá 401.

Comprobación rápida: revisa el parámetro del método @PostMapping("/login") en tu LoginController. Si tiene username, o bien cámbialo a email en Spring Boot, o cambia email por username en tu AuthService de Angular.

2. La contraseña del DataSeed no se guardó cifrada con el mismo PasswordEncoder
Asegúrate de que en DataSeed estás inyectando el mismo PasswordEncoder (BCryptPasswordEncoder) que usa Spring Security:

Java
.password(passwordEncoder.encode("User123"))
Si en DataSeed guardaste la contraseña en texto plano o usaste un PasswordEncoder distinto al que tiene registrado el AuthenticationManager, la comprobación fallará y devolverá 401.

3. El UserDetailsService activo no es el que consulta UsuarioRepository
Si en tu consola de Spring Boot o en tu clase ConfigUserDetailsService todavía queda algún InMemoryUserDetailsManager (o un @Bean duplicado en otro paquete), seguirá buscando en memoria en lugar de en H2.

Cómo confirmarlo en 10 segundos
Pon un System.out.println (o un breakpoint) en dos sitios:

Al inicio del método login de tu LoginController para ver qué llegan en email y password.

Dentro del userDetailsService() en ConfigUserDetailsService:

Java
System.out.println("Buscando usuario: " + email);
Con eso verás al instante si el email llega null, si el usuario no existe en H2 o si falla el hash de la contraseña. Si me pegas tu LoginController, te lo señalo exacto.

@PostMapping("/login")

public ResponseEntity<LoginResponse> doLogin(@RequestBody LoginRequest loginRequest) {

return ResponseEntity.status(201)

.body(authService.doLogin(loginRequest));

}

El controlador está bien planteado: devuelve un 201 con el LoginResponse delegando en authService.doLogin(loginRequest).

Como la petición ya está entrando en doLogin(...) pero termina devolviendo 401, el motivo está dentro de LoginRequest o authService.doLogin(...). Comprueba estos dos archivos:

LoginRequest (el nombre del campo):

Desde Angular estás enviando { "email": "user@user.com", "password": "User123" }.

Si en tu clase/record LoginRequest el campo se llama username en lugar de email, Spring lo recibe como null y la autenticación falla siempre con 401.

authService.doLogin(loginRequest) (qué le pasas al AuthenticationManager):
Asegúrate de que estás autenticando con loginRequest.email() y loginRequest.password() (sin añadir prefijos ni usar un campo vacío):

Java
Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
                loginRequest.email(), // o loginRequest.username() si lo llamaste así
                loginRequest.password()
        )
);
Pásame el código de LoginRequest y authService.doLogin(...) para ver exactamente qué está devolviendo el 401.

Ya no da error, pero no redirige tras logearse

Eso ocurre casi con total seguridad porque Spring Boot te está devolviendo el token bajo otro nombre de propiedad en el JSON (por ejemplo accessToken, jwt o tokenAcceso en lugar de token).

El flujo que provoca que no se mueva de /login es este:

El POST /auth/login responde 200/201 (por eso ya no da error).

En AuthService, la condición if (response.token) da false porque response.token es undefined.

Por tanto, no se guarda el token y this.isAuthenticated() sigue siendo false.

LoginPage ejecuta this.router.navigate(['/usuarios']), pero el authGuard ve que isAuthenticated() es false y te devuelve al instante a /login.

Cómo comprobarlo en 5 segundos
Abre las DevTools del navegador (F12) → pestaña Network (Red) → pulsa en la petición login → pestaña Response (Respuesta) y mira exactamente cómo se llama el campo del JSON.

Cómo solucionarlo
En tu src/app/services/auth.service.ts, actualiza la interfaz LoginResponse y la línea del tap con el nombre real que devuelve tu backend. Por ejemplo, si devuelve accessToken:

TypeScript
export interface LoginResponse {
  token?: string;
  accessToken?: string;
}

login(credentials: LoginRequest, recordar = false): Observable<LoginResponse> {
  return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
    tap((response) => {
      const token = response.token ?? response.accessToken;
      if (token) {
        this.saveToken(token, recordar);
        this.isAuthenticated.set(true);
      }
    })
  );
}
Si en la pestaña Response ves que el campo se llama de otra manera (o si login sí devuelve token y el problema está en otra cosa), pégame el JSON de respuesta y lo ajustamos al momento.

es un token

Si el JSON ya devuelve la propiedad token, entonces el guardado en AuthService está bien. Para encontrar exactamente por qué no redirige a /usuarios, revisa estas 3 causas en orden:

1. El authGuard te está rebotando de vuelta a /login
Abre DevTools (F12) → pestaña Application (Aplicación) → Local Storage / Session Storage en http://localhost:4200 y comprueba si aparece la clave jwt_token.

Si NO aparece jwt_token: significa que saveToken(...) no se ejecutó (por ejemplo, si el backend devuelve un string plano en vez de un objeto JSON { "token": "..." }, o si response.token llegó vacío).

Si SÍ aparece jwt_token: entonces isAuthenticated() sí debería ser true. Asegúrate de que en auth.service.ts se llame this.isAuthenticated.set(true) antes de que LoginPage navegue a /usuarios.

2. /usuarios está fallando o devolviendo 401/403 al cargar
Si el interceptor sí adjunta el token pero al entrar en /usuarios el UsuarioService recibe un error del backend (o la ruta no coincide), la página puede quedarse en blanco o redirigir. Revisa en Network (Red) si después de la petición login aparece una petición GET /usuarios y qué código de estado devuelve.

3. Comprobación rápida con console.log en login-page.ts
Pon un console.log justo dentro del next de onSubmit() para ver qué está llegando y qué devuelve el navigate:

TypeScript
this.authService.login({ email, password }, recordar).subscribe({
  next: (res) => {
    console.log('Respuesta login:', res);
    console.log('¿Autenticado?:', this.authService.isAuthenticated());
    this.cargando.set(false);
    this.router.navigate(['/usuarios']).then((ok) => {
      console.log('¿Navegación a /usuarios exitosa?:', ok);
    });
  },
  error: (err) => {
    console.error('Error login:', err);
    this.cargando.set(false);
    // ...
  },
});
Con lo que te salga en la consola (Respuesta login, ¿Autenticado? y ¿Navegación exitosa?) sabremos exactamente en qué línea se está frenando. Pégamelo y lo arreglamos al instante.

Respuesta login:

Object { accessToken: "eyJ0eXBlIjoiSldUIiwiYWxnIjoiSFMzODQifQ.eyJzdWIiOiJhZG1pbkBhZG1pbi5jb20iLCJyb2xlIjoiW1JPTEVfQURNSU5dIiwiaWF0IjoxNzk3NTI1NzQxLCJleHAiOjE3OTc1MjkzNDF9.04PcWgxG0KEx_6B04EQgCy7hnaqgF--A9_c92s0OJQmSgpbaHfaR_i1I3n4sZv5H" }

login-page.ts:61:17

¿Autenticado?: false login-page.ts:62:17

¿Navegación a /usuarios exitosa?: false

¡Ahí está el fallo exacto! La respuesta del backend sí llega bien, pero la propiedad del JSON se llama accessToken, no token:

JSON

Tree

Código
{
  "accessToken": "eyJ0eXBlIjoiSldUIiwiYWxnIjoiSFMzODQifQ..."
}
Por eso en AuthService, if (response.token) daba false: no guardaba el token, isAuthenticated() se quedaba en false, y el authGuard te bloqueaba la navegación a /usuarios.

Solución en src/app/services/auth.service.ts
Cambia token por accessToken en la interfaz LoginResponse y dentro del tap:

TypeScript
export interface LoginResponse {
  accessToken: string;
}

login(credentials: LoginRequest, recordar = false): Observable<LoginResponse> {
  return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
    tap((response) => {
      if (response.accessToken) {
        this.saveToken(response.accessToken, recordar);
        this.isAuthenticated.set(true);
      }
    })
  );
}
Guarda auth.service.ts y vuelve a probar el login: ahora verás ¿Autenticado?: true, ¿Navegación a /usuarios exitosa?: true y te llevará directo a /usuarios. (Y si quieres, ya puedes quitar los console.log de login-page.ts).

Sigue asi Respuesta login:

Object { accessToken: "eyJ0eXBlIjoiSldUIiwiYWxnIjoiSFMzODQifQ.eyJzdWIiOiJhZG1pbkBhZG1pbi5jb20iLCJyb2xlIjoiW1JPTEVfQURNSU5dIiwiaWF0IjoxNzk3NTI1ODkzLCJleHAiOjE3OTc1Mjk0OTN9.25t_bnDMZyJwKthQUOf4KL3dgxp1ZNjrtT-ZGWBKlOCfHE2GryAZAuNeNxlCZ72K" }

login-page.ts:61:17

¿Autenticado?: false login-page.ts:62:17

¿Navegación a /usuarios exitosa?: false

El console.log te lo está diciendo claro: Respuesta login trae accessToken, pero ¿Autenticado? sigue en false.

Eso significa que en tu AuthService (src/app/services/auth.service.ts) todavía se está ejecutando la comprobación anterior (if (response.token)) o no se ha guardado el cambio.

Asegúrate de que tu método login en src/app/services/auth.service.ts quede exactamente así:

TypeScript
login(credentials: LoginRequest, recordar = false): Observable<LoginResponse> {
  return this.http.post<LoginResponse>(`${this.apiUrl}/login`, credentials).pipe(
    tap((response) => {
      const token = response.accessToken;
      if (token) {
        this.saveToken(token, recordar);
        this.isAuthenticated.set(true);
      }
    })
  );
}
Comprueba estas 3 cosas si sigue dando false:
Que auth.service.ts esté guardado y ng serve haya recompilado (sin errores en la terminal).

Que saveToken no esté fallando ni limpiando mal el storage. Reemplaza el tap por esto para confirmarlo al instante:

TypeScript
tap((response) => {
  console.log('Guardando accessToken:', response.accessToken);
  if (response.accessToken) {
    this.saveToken(response.accessToken, recordar);
    this.isAuthenticated.set(true);
  }
})
Que no tengas dos archivos auth.service.ts / auth.ts distintos y login-page.ts esté importando el que no editaste. Revisa la ruta del import { AuthService } from ... arriba en login-page.ts.

Funciona perfectamente. Ahora necesito poder cambiar en Sprin el tiempo de caducidad del token

Para poder cambiar cómodamente el tiempo de caducidad del JWT en Spring Boot sin tener que recompilar el código, lo mejor es definir una propiedad en application.properties (o application.yml) e inyectarla con @Value en tu JwtAccessTokenService.

1. Define la propiedad en src/main/resources/application.properties
El valor más habitual se indica en milisegundos (por ejemplo, 1 hora = 3600000 ms, o 1 día = 86400000 ms):

Properties
# Tiempo de caducidad del JWT en milisegundos
jwt.expiration=3600000
(Valores de referencia rápidos:)

1 minuto (útil para probar que caduca): 60000

15 minutos: 900000

1 hora: 3600000

24 horas: 86400000

2. Inyéctala en tu JwtAccessTokenService
Como usas jjwt 0.13.0, en el método donde construyes el token solo tienes que añadir el campo con @Value("${jwt.expiration}") y usarlo en .expiration(...):

Java
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
public class JwtAccessTokenService {

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    // ... resto de tus campos y clave secreta ...

    public String generateAccessToken(String username /* o Authentication / UserDetails */) {
        Instant ahora = Instant.now();
        Instant expiracion = ahora.plusMillis(jwtExpirationMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expiracion))
                // .claim("role", ...)
                // .signWith(secretKey)
                .compact();
    }
}
(Nota: si antes calculabas la fecha con new Date(System.currentTimeMillis() + ...), simplemente sustituye el número fijo por jwtExpirationMs.)

3. Reinicia y prueba
A partir de ahora, cada vez que quieras cambiar cuánto dura la sesión (por ejemplo, poner jwt.expiration=60000 para comprobar en Angular que tras 1 minuto te devuelve 401 y te saca del sistema), solo tienes que editar esa línea en application.properties y reiniciar Spring Boot.

Ayudame a crear un boton para cerrar sesion aqui <div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">

<div

class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0">

U

</div>

<div class="min-w-0">

<div class="fw-semibold text-dark small text-truncate">Usuario</div>

</div>

</div>

Para añadir un botón de cerrar sesión justo en ese bloque del perfil en tu navbar, puedes colocar un botón de icono discreto a la derecha usando ms-auto (o un botón de texto debajo). Aquí tienes las dos piezas actualizadas para tu navbar.html y navbar.ts:

1. En navbar.html
HTML
<div class="border rounded-3 p-2 d-flex align-items-center gap-3 bg-white">
  <div
    class="avatar-sm rounded-circle bg-primary-subtle text-primary fw-semibold d-flex align-items-center justify-content-center flex-shrink-0"
  >
    U
  </div>
  <div class="min-w-0 flex-grow-1">
    <div class="fw-semibold text-dark small text-truncate">Usuario</div>
  </div>
  <button
    type="button"
    class="btn btn-sm btn-link text-secondary p-1 logout-btn"
    (click)="cerrarSesion()"
    title="Cerrar sesión"
    aria-label="Cerrar sesión"
  >
    <svg
      width="18"
      height="18"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="1.8"
      stroke-linecap="round"
      stroke-linejoin="round"
    >
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
      <polyline points="16 17 21 12 16 7" />
      <line x1="21" x2="9" y1="12" y2="12" />
    </svg>
  </button>
</div>
2. En navbar.ts
Inyecta AuthService y Router, y añade el método cerrarSesion():

TypeScript
import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../services/auth.service'; // Ajusta la ruta si es distinta

interface NavItem {
  label: string;
  route: string;
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class Navbar {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly tuEspacioItems: NavItem[] = [
    { label: 'Resumen', route: '/resumen' },
    { label: 'Temario', route: '/temario' },
    { label: 'Tests', route: '/tests' },
    { label: 'Etiquetas', route: '/etiquetas' },
  ];

  readonly gestionItems: NavItem[] = [
    { label: 'Usuarios', route: '/usuarios' },
  ];

  cerrarSesion(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
(Si tu AuthService no tiene aún logout(), basta con que dentro borre el token de localStorage y sessionStorage, y ponga this.isAuthenticated.set(false)).

3. En navbar.css (opcional, para el efecto hover en rojo)
CSS
.logout-btn {
  transition: color 0.15s ease;
}

.logout-btn:hover {
  color: #dc3545 !important;
}
En caso de que mi token caduque, me reenvian al login?

No automáticamente, a menos que tengas configurado el interceptor o el guard para comprobar la caducidad o capturar el error 401 Unauthorized.

Con lo que tienes montado ahora mismo:

Tu authGuard solo comprueba si existe un token guardado (isAuthenticated()). Si el token caduca mientras estás dentro de la app (o si vuelves a entrar horas después), el token sigue en localStorage/sessionStorage, así que el authGuard te dejará pasar.

Cuando hagas cualquier petición a Spring Boot (por ejemplo GET /etiquetas o GET /usuarios), el backend detectará que el JWT ha caducado y responderá con 401 Unauthorized.

Si no capturas ese 401, el usuario se quedará en la pantalla actual viendo un error de carga ("No se pudieron cargar las etiquetas...") en lugar de ir al login.

Cómo hacer que te redirija al /login automáticamente cuando caduque
Solo tienes que añadir un catchError en tu jwtInterceptor (src/app/interceptors/jwt.interceptor.ts) para que, cuando cualquier petición devuelva 401 (excepto la del propio /auth/login), haga logout() y navegue a /login:

TypeScript
import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const token = authService.getToken();

  const authReq = token
    ? req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`,
        },
      })
    : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      // Si el backend responde 401 y NO es la petición de login, el token caducó o no es válido
      if (error.status === 401 && !req.url.includes('/auth/login')) {
        authService.logout();
        router.navigate(['/login']);
      }
      return throwError(() => error);
    })
  );
};
Con esto, en cuanto el token caduque y el usuario pulse cualquier botón o recargue una página que consulte la API, Angular borrará el token caducado y lo enviará directamente a /login.

Tira un 403 pero no redirige, simplemente no carga los datos detail "No tienes permiso para realizar esta operación"

status 403

title "Acceso denegado"

type "https://oposiciones.salesianos.edu/errores/acceso-denegado"

timestamp "2026-12-17T17:11:18.766201900Z"

Ese 403 Forbidden ("No tienes permiso para realizar esta operación") no significa que tu token haya caducado —si hubiese caducado devolvería 401 Unauthorized—.

Lo que significa un 403 es que Spring Security sí te ha identificado, pero el usuario con el que entraste (probablemente user@user.com, con rol USER) no tiene permiso (ADMIN) para consultar ese endpoint.

Por eso no te redirige: tu jwtInterceptor está escuchando solo el código 401 (sesión no válida/caducada), no el 403 (falta de permisos).

Qué deberías hacer según lo que busques
1. Si quieres que el usuario USER también sea redirigido al intentar entrar donde no tiene permiso
En tu jwtInterceptor (src/app/interceptors/jwt.interceptor.ts), cambia la condición para capturar también el 403, pero sin hacer logout() si no quieres echarle de la aplicación (por ejemplo, mandándolo a /resumen o /login según prefieras):

TypeScript
if (error.status === 401 && !req.url.includes('/auth/login')) {
  authService.logout();
  router.navigate(['/login']);
} else if (error.status === 403) {
  // Opción A: redirigir a una página permitida (ej. /resumen o /etiquetas)
  router.navigate(['/resumen']);

  // Opción B: si realmente quieres expulsarlo al login:
  // authService.logout();
  // router.navigate(['/login']);
}
2. Si el error te salta en un endpoint al que USER SÍ debería poder entrar (como /etiquetas)
Revisa las reglas de autorización en tu SecurityConfig (o en @PreAuthorize de los controladores):

Por ejemplo, en tu SecurityConfig puede que tengas restringida la ruta con .hasRole("ADMIN") en lugar de .authenticated() o .hasAnyRole("USER", "ADMIN").

O si estás entrando a /usuarios con user@user.com (ROLE_USER), es normal que el backend devuelva 403 si la gestión de usuarios es solo para ADMIN. En ese caso, prueba iniciando sesión con admin@admin.com / Admin123!.

Funciona todo, pero se ha roto algo al crear un Test en el Dto public record CrearTestRequest(

@NotBlank(message = "El nombre del test es obligatorio")

@Size(max = 150, message = "El nombre no puede superar los 150 caracteres")

String nombre,



String descripcion,



@NotNull(message = "El id del creador es obligatorio")

Long creadorId,



Set<Long> etiquetaIds,



@NotEmpty(message = "El test debe incluir al menos una pregunta")

@Valid

List<PreguntaTestRequest> preguntas

) {

}

El problema casi seguro está en @NotNull(message = "El id del creador es obligatorio") Long creadorId (o en que el frontend dejó de enviar creadorId / el backend ahora usa el usuario autenticado por JWT).

Aquí tienes las 2 causas más habituales cuando un CrearTestRequest se rompe tras añadir JWT:

1. El creadorId ya no se envía (o es mejor sacarlo del JWT)
Ahora que tienes autenticación JWT, lo normal es que el backend obtenga el creador directamente del usuario autenticado (SecurityContextHolder / @AuthenticationPrincipal), en lugar de confiar en un creadorId que venga en el JSON.

Solución recomendada: Quita @NotNull de creadorId en CrearTestRequest (o elimina el campo si ya no lo usas en el servicio):

Java
public record CrearTestRequest(
        @NotBlank(message = "El nombre del test es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        String descripcion,

        Long creadorId, // opcional si lo sacas del token JWT

        Set<Long> etiquetaIds,

        @NotEmpty(message = "El test debe incluir al menos una pregunta")
        @Valid
        List<PreguntaTestRequest> preguntas
) {
}
2. Errores de validación o deserialización en preguntas o imports
Si el error te salta en compilación o al hacer el POST, comprueba también:

Imports de Jakarta Validation: Asegúrate de importar jakarta.validation.Valid y jakarta.validation.constraints.* (NotBlank, NotEmpty, NotNull, Size) y no javax.validation.*.

Estructura de PreguntaTestRequest: Al llevar @Valid sobre List<PreguntaTestRequest> preguntas, cualquier campo inválido dentro de cada pregunta hará que falle toda la petición con 400 Bad Request.

Pásame el mensaje de error exacto (de la consola de Spring o la respuesta JSON del 400/500) y te digo al momento qué línea exacta es.

2026-12-17T18:41:48.675+01:00 WARN 28728 --- [oposiciones] [nio-8080-exec-1] o.h.v.i.m.a.CascadingMetaDataBuilder : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CrearTestRequest#com.salesianos.dam.oposiciones.dto.CrearTestRequest(String, String, Long, Set, List)

2026-12-17T18:41:48.680+01:00 WARN 28728 --- [oposiciones] [nio-8080-exec-1] o.h.v.i.m.a.CascadingMetaDataBuilder : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: preguntas

2026-12-17T18:41:48.681+01:00 WARN 28728 --- [oposiciones] [nio-8080-exec-1] o.h.v.i.m.a.CascadingMetaDataBuilder : HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s). Affected element: CrearTestRequest#preguntas()

Ese mensaje es solo una advertencia (WARN), no es un error que rompa la ejecución, pero te está avisando de un cambio en Hibernate Validator (incluido en Spring Boot 4 / Jakarta Validation):

Plaintext
HV000271: Using `@Valid` on a container (java.util.List) is deprecated. You should apply the annotation on the type argument(s).
Básicamente, @Valid ya no se pone encima de List<PreguntaTestRequest>, sino dentro de los ángulos <>, delante de PreguntaTestRequest, para validar cada elemento de la lista.

Solución en CrearTestRequest.java
Cambia @Valid List<PreguntaTestRequest> preguntas por List<@Valid PreguntaTestRequest> preguntas:

Java
public record CrearTestRequest(
        @NotBlank(message = "El nombre del test es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "El id del creador es obligatorio")
        Long creadorId,

        Set<Long> etiquetaIds,

        @NotEmpty(message = "El test debe incluir al menos una pregunta")
        List<@Valid PreguntaTestRequest> preguntas
) {
}
Con esto desaparecerán los tres WARN HV000271 de la consola.

¿Sigue fallando el POST para crear el test después de este cambio? Si te devuelve un 400, 403 o 500 en el navegador/Postman, pégame la respuesta o la traza de error y lo revisamos al momento.

Sale esto con una cuenta de admin detail "No tienes permiso para realizar esta operación"

status 403

title "Acceso denegado"

type "https://oposiciones.salesianos.edu/errores/acceso-denegado"

timestamp "2026-12-17T17:48:25.860109500Z"

Que te devuelva un 403 Forbidden usando una cuenta de ADMIN significa que Spring Security está recibiendo tu token y validándolo, pero en el momento de comprobar los permisos (hasRole('ADMIN') o similar), el rol que tienes en el SecurityContextHolder no coincide con el que exige el endpoint.

Con el JSON del token que pegaste antes se ve la pista clave:

JSON
"role": "[ROLE_ADMIN]"
Fíjate en esos corchetes: "[ROLE_ADMIN]".

Aquí tienes las 3 causas exactas de por qué un ADMIN recibe 403 y cómo comprobar cuál te está pasando:

1. En JwtAuthenticationFilter, el rol llega con corchetes [ROLE_ADMIN]
Cuando tu JwtAccessTokenService generó el token, guardó el role convirtiendo la colección Collection<? extends GrantedAuthority> a texto (.toString()), por lo que en el JWT quedó literalmente la cadena "[ROLE_ADMIN]" en lugar de "ROLE_ADMIN" o "ADMIN".

Al reconstruir el SimpleGrantedAuthority en tu JwtAuthenticationFilter, si haces:

Java
new SimpleGrantedAuthority(role)
la autoridad que se mete en el SecurityContext es [ROLE_ADMIN] (con los corchetes incluidos), y cuando Spring Security comprueba hasRole("ADMIN"), busca exactamente ROLE_ADMIN → no coincide → 403 Acceso denegado.

Solución rápida en JwtAuthenticationFilter (o en JwtAccessTokenService):

En JwtAccessTokenService (al crear el token), guarda el rol sin corchetes (por ejemplo, roles.stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(",")) o solo el primero).

En JwtAuthenticationFilter (al leer el token), asegúrate de limpiar los corchetes si ya vienen en el token:

Java
String roleLimpio = role.replace("[", "").replace("]", "").trim();
// Si no empieza por ROLE_, añádelo:
// if (!roleLimpio.startsWith("ROLE_")) roleLimpio = "ROLE_" + roleLimpio;
List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(roleLimpio));
2. Falta el prefijo ROLE_ al comprobar con hasRole
Si en tu SecurityConfig o @PreAuthorize usas .hasRole("ADMIN") / @PreAuthorize("hasRole('ADMIN')"), Spring busca exactamente la autoridad ROLE_ADMIN.

Si en tu JwtAuthenticationFilter creas new SimpleGrantedAuthority("ADMIN") (sin ROLE_), también devolverá 403.

3. Comprobación de 5 segundos en tu JwtAuthenticationFilter
Pon este System.out.println justo antes de filterChain.doFilter(request, response); en tu JwtAuthenticationFilter:

Java
System.out.println("Usuario autenticado: " + auth.getName() + " | Authorities: " + auth.getAuthorities());
Cuando hagas la petición desde Angular, mira la consola de Spring Boot:

Si te sale Authorities: [[ROLE_ADMIN]] (doble corchete), es la causa 1 (los corchetes en el claim role).

Si te sale Authorities: [ADMIN], es la causa 2 (falta ROLE_).

Si no se imprime nada, el filtro no está metiendo el usuario en el SecurityContextHolder para esa ruta.

Cannot resolve symbol 'auth'

Cannot resolve symbol 'auth'

Ese error de compilación ocurre simplemente porque en tu JwtAuthenticationFilter la variable no se llama auth (seguramente la llamaste authentication, authToken, usernamePasswordAuthenticationToken, o similar).

En lugar de usar auth, puedes imprimirlo directamente desde el SecurityContextHolder, que funciona siempre independientemente de cómo hayas llamado a tu variable:

Java
System.out.println("Autenticación actual: " + SecurityContextHolder.getContext().getAuthentication());
Pon esa línea justo antes de filterChain.doFilter(request, response); y te mostrará en consola tanto el usuario (Name) como sus roles (Granted Authorities) para comprobar si lleva los corchetes [[ROLE_ADMIN]].

Autenticación actual: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

¡Perfecto! Tu JwtAuthenticationFilter está completamente bien:

Plaintext
Username=admin@admin.com
Granted Authorities=[ROLE_ADMIN]
Authenticated=true
Eso descarta por completo el problema de los corchetes o el filtro JWT. El usuario admin@admin.com llega autenticado y con el rol exacto ROLE_ADMIN al controlador.

Si aun teniendo ROLE_ADMIN y Authenticated=true te sigue devolviendo 403 Acceso denegado, el bloqueo está ocurriendo después de pasar el filtro JWT, en uno de estos dos sitios:

1. En el SecurityConfig o en una anotación @PreAuthorize
Revisa la regla de seguridad que protege el endpoint al que estás llamando (por ejemplo POST /tests):

Si tienes hasAuthority("ADMIN") en lugar de hasRole("ADMIN"): como tu autoridad es ROLE_ADMIN, hasAuthority("ADMIN") siempre devuelve 403.

Si tienes hasRole("ROLE_ADMIN") (duplicando el prefijo ROLE_): Spring busca ROLE_ROLE_ADMIN y siempre devuelve 403.

Lo correcto es: .hasRole("ADMIN") o .hasAuthority("ROLE_ADMIN").

Si en el controlador tienes un @PreAuthorize con una expresión distinta o comprobando USER en lugar de ADMIN (p. ej. @PreAuthorize("hasRole('USER')") sin incluir 'ADMIN').

2. Dentro del propio TestService o controlador (lanzando AccessDeniedException manualmente)
Como el mensaje de error es personalizado:

JSON
"title": "Acceso denegado",
"detail": "No tienes permiso para realizar esta operación"
comprueba en tu TestController / TestService si tienes algún if que compruebe que el usuario autenticado coincida con el creadorId del CrearTestRequest (o con el rol) y lance AccessDeniedException.

Pásame el método del controlador (y si tienes @PreAuthorize o la regla en SecurityConfig para esa ruta) y te señalo la línea exacta.

Te paso mi securityConfig package com.salesianos.dam.oposiciones.seguridad;



import com.salesianos.dam.oposiciones.seguridad.error.JwtAccessDeniedHandler;

import com.salesianos.dam.oposiciones.seguridad.error.JwtAuthenticationEntryPoint;

import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.config.Customizer;

import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;

import org.springframework.web.cors.CorsConfigurationSource;

import org.springframework.web.cors.UrlBasedCorsConfigurationSource;



import java.util.List;



@Configuration

@EnableWebSecurity

@RequiredArgsConstructor

public class SecurityConfig {



private final JwtAuthenticationFilter jwtAuthenticationFilter;

private final JwtAccessDeniedHandler jwtAccessDeniedHandler;

private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;



@Bean

public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

http

.cors(Customizer.withDefaults()) // Activa CORS en Spring Security

.csrf(AbstractHttpConfigurer::disable)

.sessionManagement(session ->

session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

.formLogin(AbstractHttpConfigurer::disable)

.logout(AbstractHttpConfigurer::disable)

.httpBasic(AbstractHttpConfigurer::disable)

.authorizeHttpRequests(auth -> auth

.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Permite preflight OPTIONS

.requestMatchers("/error").permitAll()

.requestMatchers(HttpMethod.POST, "/auth/login").permitAll()

.requestMatchers("/api/jwt/**").permitAll()

.anyRequest().authenticated()

)

.exceptionHandling(excep ->

excep

.authenticationEntryPoint(jwtAuthenticationEntryPoint)

.accessDeniedHandler(jwtAccessDeniedHandler)

)

.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);



return http.build();

}



// CORS para Angular

@Bean

public CorsConfigurationSource corsConfigurationSource() {

CorsConfiguration config = new CorsConfiguration();

config.setAllowedOrigins(List.of("http://localhost:4200"));

config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

config.setAllowedHeaders(List.of("*"));

config.setAllowCredentials(true);



UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

source.registerCorsConfiguration("/**", config);

return source;

}



@Bean

public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {

return config.getAuthenticationManager();

}

}

Tu SecurityConfig está completamente bien: no tiene ningún .hasRole(...) ni .hasAuthority(...) que bloquee la petición, solo pide .anyRequest().authenticated(), y ya comprobamos antes que tu JwtAuthenticationFilter está autenticando a admin@admin.com con ROLE_ADMIN.

Eso confirma al 100% que el 403 Acceso denegado ("No tienes permiso para realizar esta operación") no sale de SecurityConfig, sino de uno de estos dos sitios (cuando la petición ya está entrando al controlador o al servicio):

Una anotación @PreAuthorize en tu TestController (o en otro método del controlador), si tienes @EnableMethodSecurity activado en alguna otra clase de configuración.

Un throw new AccessDeniedException(...) manual dentro de tu TestService o TestController (por ejemplo, comprobando que el creadorId del CrearTestRequest coincida con el usuario autenticado, o comprobando el rol).

Pásame el código de tu TestController (el método @PostMapping que crea el test) y el método correspondiente de TestService para ver exactamente qué línea está lanzando el 403.

@RestController

@RequestMapping("/tests")

@RequiredArgsConstructor

public class TestController {



private final TestService testService;



@GetMapping

public PageResponse<TestResumenResponse> listarCatalogo(

@RequestParam(required = false) Long etiquetaId,

@RequestParam(defaultValue = "0") int page,

@RequestParam(defaultValue = "10") int size

) {

Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

return testService.listarCatalogo(etiquetaId, pageable);

}



@GetMapping("/{id}")

public TestDetalleResponse obtenerDetalle(@PathVariable Long id) {

return testService.obtenerDetalle(id);

}



@PostMapping

public ResponseEntity<TestDetalleResponse> crearTest(@Valid @RequestBody CrearTestRequest request) {

TestDetalleResponse creado = testService.crearTest(request);

URI location = URI.create("/tests/" + creado.id());

return ResponseEntity.created(location).body(creado);

}

}

Tu TestController está completamente limpio: no tiene ninguna anotación @PreAuthorize ni comprobación de roles.

Por tanto, el 403 Acceso denegado ("No tienes permiso para realizar esta operación") se está lanzando obligatoriamente en uno de estos dos sitios:

1. En TestService.crearTest(request)
Revisa el método crearTest de tu TestService. Si tienes un throw new AccessDeniedException(...) manual (por ejemplo, comprobando que el usuario autenticado coincida con el creadorId del CrearTestRequest), ahí está el bloqueo.

2. En un @ControllerAdvice / GlobalExceptionHandler
Si tu GlobalExceptionHandler captura alguna otra excepción de seguridad o de negocio (o AuthorizationDeniedException de Spring Security) y la devuelve siempre como 403 Acceso denegado.

Pásame el método crearTest de tu TestService (y si tienes un GlobalExceptionHandler, dime qué excepciones captura) para señalarte la línea exacta que está devolviendo el 403.

@Transactional

public TestDetalleResponse crearTest(CrearTestRequest request) {

Usuario creador = usuarioRepository.findById(request.creadorId())

.orElseThrow(() -> new EntidadNoEncontradaException("No existe el usuario con id: " + request.creadorId()) {});



Set<Etiqueta> etiquetas = new HashSet<>();

if (request.etiquetaIds() != null && !request.etiquetaIds().isEmpty()) {

etiquetas.addAll(etiquetaRepository.findAllById(request.etiquetaIds()));

}



Test test = Test.builder()

.nombre(request.nombre())

.descripcion(request.descripcion())

.creador(creador)

.etiquetas(etiquetas)

.activo(true)

.build();



for (PreguntaTestRequest item : request.preguntas()) {

Pregunta pregunta = preguntaRepository.findById(item.preguntaId())

.orElseThrow(() -> new EntidadNoEncontradaException("No existe la pregunta con id: " + item.preguntaId()) {});



PreguntaTest linea = PreguntaTest.builder()

.pregunta(pregunta)

.puntuacion(item.puntuacion())

.orden(item.orden())

.build();



test.addPregunta(linea);

}



Test guardado = testRepository.save(test);

return toDetalleResponse(guardado);

}

Ni tu TestController, ni tu TestService.crearTest(...), ni tu SecurityConfig están lanzando ese 403.

El 403 Acceso denegado con el type:

JSON
"https://oposiciones.salesianos.edu/errores/acceso-denegado"
está saliendo antes de entrar al controlador o en una excepción que captura tu JwtAccessDeniedHandler / GlobalExceptionHandler.

Para localizar la línea exacta en 5 segundos, haz estas 2 comprobaciones:

Busca ese texto en tu proyecto (IntelliJ: Ctrl + Shift + F):

Plaintext
No tienes permiso para realizar esta operación
Te llevará directo a la clase (seguramente JwtAccessDeniedHandler o GlobalExceptionHandler) que está devolviendo ese JSON.

Pon un System.out.println al inicio de crearTest en TestController (y/o en GlobalExceptionHandler):

Si se imprime: el 403 sale de una excepción dentro de crearTest (por ejemplo, si GlobalExceptionHandler está capturando EntidadNoEncontradaException o cualquier otra y devolviendo 403 por error).

Si NO se imprime: el 403 está saltando en Spring Security antes de llegar a TestController (por ejemplo, si el POST va a una ruta distinta, o hay otro filtro/@PreAuthorize).

Dime qué clase te sale al buscar "No tienes permiso para realizar esta operación" y si llegó a imprimirse el mensaje dentro de TestController.

@ExceptionHandler(AccessDeniedException.class)

public ProblemDetail handleAccesoDenegado(AccessDeniedException ex) {

return crear(HttpStatus.FORBIDDEN, "Acceso denegado", "acceso-denegado",

"No tienes permiso para realizar esta operación");

}

Ese método en tu GlobalExceptionHandler es el que está transformando la excepción en el JSON 403:

Java
@ExceptionHandler(AccessDeniedException.class)
public ProblemDetail handleAccesoDenegado(AccessDeniedException ex) {
    return crear(HttpStatus.FORBIDDEN, "Acceso denegado", "acceso-denegado",
            "No tienes permiso para realizar esta operación");
}
El problema es que el mensaje original de la excepción se está perdiendo, porque siempre devuelves el texto fijo "No tienes permiso para realizar esta operación".

1. Descubre qué está lanzando AccessDeniedException en 5 segundos
Modifica temporalmente ese método para imprimir la traza completa (stackTrace) en la consola:

Java
@ExceptionHandler(AccessDeniedException.class)
public ProblemDetail handleAccesoDenegado(AccessDeniedException ex) {
    ex.printStackTrace(); // <-- Te dirá la clase y línea EXACTA
    return crear(HttpStatus.FORBIDDEN, "Acceso denegado", "acceso-denegado",
            "No tienes permiso para realizar esta operación");
}
2. Haz la petición POST /tests de nuevo
Mira la consola de IntelliJ / Spring Boot. Te saldrá una traza que empezará por org.springframework.security.access.AccessDeniedException: ... (o java.nio.file.AccessDeniedException si importaste el paquete equivocado).

Las dos líneas justo debajo del mensaje te dirán la clase y el número de línea exacto que lanzó el error. Pégame esas primeras 5 líneas de la traza y lo solucionamos al instante.

Invalid CORS request

Ese error Invalid CORS request (que devuelve un 403 antes de llegar al controlador) aparece cuando el origen (Origin) desde el que Angular hace la petición no coincide exactamente con el que tienes permitido en SecurityConfig.

En tu SecurityConfig tienes:

Java
config.setAllowedOrigins(List.of("http://localhost:4200"));
Las 3 causas más habituales de ese Invalid CORS request son:

1. Estás abriendo Angular con [http://127.0.0.1:4200](http://127.0.0.1:4200) u otro puerto
Si en el navegador entras por [http://127.0.0.1:4200](http://127.0.0.1:4200) o en otro puerto (p. ej. 4201), Spring Security lo rechaza porque solo permite http://localhost:4200.

Solución en SecurityConfig.java: Usa setAllowedOriginPatterns en lugar de setAllowedOrigins para permitir localhost y 127.0.0.1 en desarrollo sin chocar con allowCredentials(true):

Java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
2. Tienes @CrossOrigin en algún controlador (conflicto con SecurityConfig)
Si en TestController (o en otro controlador) tienes @CrossOrigin(origins = "*") o similar, choca con allowCredentials(true) y dispara Invalid CORS request.

Solución: Quita @CrossOrigin de los controladores y deja la configuración CORS solo en SecurityConfig.

3. Estás enviando la petición desde Postman/Insomnia con un header Origin raro
Si pruebas POST /tests desde Postman/cURL y lleva un header Origin que no sea http://localhost:4200, Spring CORS también lo bloquea. Desactiva/borra el header Origin en Postman o añade ese origen a la lista.

Prueba el cambio a setAllowedOriginPatterns, reinicia Spring Boot y vuelve a lanzar el POST /tests. Si sigue saliendo Invalid CORS request, dime qué URL exacta ves en la barra del navegador de Angular.

org.springframework.security.authorization.AuthorizationDeniedException: Access Denied

at org.springframework.security.web.access.intercept.AuthorizationFilter.doFilter(AuthorizationFilter.java:99)

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387)

at org.springframework.security.web.access.ExceptionTranslationFilter.doFilter(ExceptionTranslationFilter.java:126)

at org.springframework.security.web.access.ExceptionTranslationFilter.doFilter(ExceptionTranslationFilter.java:120)

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387)

at org.springframework.security.web.session.SessionManagementFilter.doFilter(SessionManagementFilter.java:132)

at org.springframework.security.web.session.SessionManagementFilter.doFilter(SessionManagementFilter.java:86)

at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:387)

Esa traza ya te da el culpable exacto al 100%:

Plaintext
org.springframework.security.authorization.AuthorizationDeniedException: Access Denied
    at org.springframework.security.web.access.intercept.AuthorizationFilter.doFilter(AuthorizationFilter.java:99)
El AuthorizationFilter (el filtro de reglas de authorizeHttpRequests de tu SecurityConfig) es quien está rechazando la petición. Y como en tu SecurityConfig solo tienes .anyRequest().authenticated(), esto solo puede significar una cosa:

La petición está llegando sin autenticación (anonymousUser) al AuthorizationFilter.

¿Por qué antes viste Authenticated=true y ahora falla el AuthorizationFilter?
Porque cuando una petición POST falla con un 400 Bad Request o 500 Internal Server Error (por ejemplo, por el CrearTestRequest o una validación en el controlador/servicio), Spring Boot redirige internamente a /error —o en un paso previo a la respuesta— o bien en esa petición concreta el jwtInterceptor no está adjuntando la cabecera Authorization: Bearer ....

Cómo comprobarlo en 10 segundos:
Mira en las DevTools del navegador (F12 -> pestaña Red / Network):

Haz clic en la petición tests (la que sale en rojo con 403).

En Encabezados (Headers) -> Encabezados de la solicitud, comprueba si aparece Authorization: Bearer eyJ....

Si NO aparece: el problema es que el jwtInterceptor no está enviando el token en esa petición.

Mira en la consola de Spring Boot qué ruta exacta y qué usuario está pasando por el JwtAuthenticationFilter:
Pon este System.out.println justo antes de filterChain.doFilter(request, response); en tu JwtAuthenticationFilter:

Java
System.out.println("PETICIÓN: " + request.getMethod() + " " + request.getRequestURI()
        + " | AUTH: " + SecurityContextHolder.getContext().getAuthentication());
Si ves dos líneas seguidas (por ejemplo POST /tests con admin@admin.com y justo después GET /error o POST /tests con null), sabrás al instante si el token no llegó o si fue un error interno que saltó a /error.

Dime qué te imprime esa línea en la consola de Spring Boot cuando pulsas para crear el Test.

Si aparece el bearer

Si el header Authorization: Bearer ... sí está llegando en la petición desde Angular, y aun así te salta:

Plaintext
org.springframework.security.authorization.AuthorizationDeniedException: Access Denied
    at org.springframework.security.web.access.intercept.AuthorizationFilter.doFilter(AuthorizationFilter.java:99)
solo quedan 2 causas posibles para que AuthorizationFilter rechace la petición teniendo .anyRequest().authenticated() en tu SecurityConfig:

1. En el SecurityConfig, /error o un segundo filtro no tiene el SecurityContext (muy común en POST)
Cuando Spring Boot recibe un POST /tests que falla al deserializar el JSON o al validar el @RequestBody (por ejemplo, si el CrearTestRequest tiene un error de validación 400, o una excepción interna 500), Spring hace un FORWARD interno hacia /error. En ese segundo paso interno, el filtro JWT puede no ejecutarse (OncePerRequestFilter), dejando el SecurityContext vacío y provocando un 403 AuthorizationDeniedException que oculta el error real (400 o 500).

Cómo comprobarlo: Mira la consola de Spring Boot buscando si antes del 403 aparece un WARN o ERROR (o si en tu JwtAuthenticationFilter se ejecuta POST /tests y el método crearTest devuelve error).

Solución rápida en SecurityConfig.java: Añade dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll() en tu authorizeHttpRequests (importando jakarta.servlet.DispatcherType):

Java
.authorizeHttpRequests(auth -> auth
        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
        .requestMatchers("/error").permitAll()
        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
        .requestMatchers("/api/jwt/**").permitAll()
        .anyRequest().authenticated()
)
En cuanto añadas esa línea y reinicies, en lugar del 403 falso verás el código de error real (400 Bad Request o 500) con el detalle exacto de qué falló en CrearTestRequest.

2. Tu JwtAuthenticationFilter está ignorando el Bearer en POST /tests
Si en tu JwtAuthenticationFilter tienes un shouldNotFilter o un if que excluye ciertas rutas (o si lanza una excepción silenciosa al validar ese token en concreto y sigue la cadena sin autenticar), AuthorizationFilter verá al usuario como anónimo.

Pon este System.out.println justo antes de filterChain.doFilter(request, response); en tu JwtAuthenticationFilter para confirmarlo en una sola prueba:

Java
System.out.println("PETICIÓN: " + request.getMethod() + " " + request.getRequestURI()
        + " | AUTH: " + SecurityContextHolder.getContext().getAuthentication());
Con la línea de dispatcherTypeMatchers(...) en SecurityConfig casi seguro que se desvela inmediatamente el error real. Dime qué te devuelve ahora en la pestaña Red (Network) o qué imprime la consola.

2026-12-17T22:32:59.310+01:00 WARN 22488 --- [oposiciones] [ main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning

Ese mensaje es solo una advertencia (WARN) muy habitual al arrancar Spring Boot con JPA, no tiene nada que ver con el error 403 ni impide que la aplicación funcione.

Te avisa de que Spring mantiene la sesión de Hibernate/JPA abierta durante todo el ciclo de vida de la petición HTTP (por si una vista Thymeleaf/JSP necesitara cargar relaciones LAZY). Como tú estás haciendo una API REST que devuelve DTOs JSON para Angular, no lo necesitas y, de hecho, es buena práctica desactivarlo.

Cómo quitar ese aviso
Añade esta línea en tu src/main/resources/application.properties:

Properties
spring.jpa.open-in-view=false
(Si tienes algún error al serializar un DTO por usar LAZY fuera de una transacción, basta con asegurarte de que el método de tu servicio lleve @Transactional(readOnly = true) o @Transactional, como ya tienes en crearTest).

Volviendo al 403 en POST /tests: si ya añadiste dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll() en tu SecurityConfig y reiniciaste, dime qué código/mensaje te devuelve ahora la petición POST /tests en la pestaña Red (Network) del navegador (o qué imprimió tu System.out.println en JwtAuthenticationFilter).

package com.salesianos.dam.oposiciones.seguridad.jwt;



import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;

import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.beans.factory.annotation.Qualifier;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.web.authentication.WebAuthenticationDetails;

import org.springframework.stereotype.Component;

import org.springframework.util.StringUtils;

import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.web.servlet.HandlerExceptionResolver;



import java.io.IOException;



@Component

@RequiredArgsConstructor

public class JwtAuthenticationFilter extends OncePerRequestFilter {



private final JwtAccessTokenService jwtAccessTokenService;

private final UserDetailsService userDetailsService;



@Autowired

@Qualifier("handlerExceptionResolver")

private HandlerExceptionResolver exceptionResolver;



@Override

protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {



/*

TAREAS DEL FILTRO

- Extraer el token del encabezado

- Validarlo

- Extraer los claims, entre ellos el sub

- Obtener el usuario a partir del sub

- Guardarlo en el contexto de seguridad



*/



String token = getJwtAccessTokenFromRequest(request);



try {



if (StringUtils.hasText(token) && jwtAccessTokenService.validateToken(token)) {



// Extraer los claims, entre ellos el sub

String username = jwtAccessTokenService.getUsernameFromToken(token);



// Obtener el usuario a partir del sub

UserDetails user = userDetailsService.loadUserByUsername(username);



// Guardarlo en el contexto de seguridad

UsernamePasswordAuthenticationToken authentication =

new UsernamePasswordAuthenticationToken(

user,

null,

user.getAuthorities());



authentication.setDetails(new WebAuthenticationDetails(request));



// Guardamos al usuario autenticado en el contexto de seguridad

SecurityContextHolder.getContext().setAuthentication(authentication);





}





filterChain.doFilter(request, response);



} catch (JwtException ex) {



exceptionResolver.resolveException(request, response, null, ex);



}





}



private String getJwtAccessTokenFromRequest(HttpServletRequest request) {



String bearerToken = request.getHeader(JwtAccessTokenService.TOKEN_HEADER);



if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(JwtAccessTokenService.TOKEN_PREFIX)) {



return bearerToken.substring(JwtAccessTokenService.TOKEN_PREFIX.length());



}



return null;

}





}

Tu JwtAuthenticationFilter está muy bien escrito y no tiene ningún fallo de lógica al autenticar. Sin embargo, hay un detalle clave en la estructura de tu try { ... } que explica perfectamente por qué un 400 o un 500 dentro de POST /tests puede estar acabando en un 403 o en un comportamiento raro:

1. Saca filterChain.doFilter(request, response); fuera del try
Ahora mismo tienes el filterChain.doFilter(...) dentro del try / catch (JwtException ex). El catch solo debería envolver la validación del token JWT, no la ejecución de toda tu aplicación (controlador, servicio, base de datos, etc.).

Déjalo así:

Java
String token = getJwtAccessTokenFromRequest(request);

try {
    if (StringUtils.hasText(token) && jwtAccessTokenService.validateToken(token)) {
        String username = jwtAccessTokenService.getUsernameFromToken(token);
        UserDetails user = userDetailsService.loadUserByUsername(username);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities());

        authentication.setDetails(new WebAuthenticationDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
} catch (JwtException ex) {
    exceptionResolver.resolveException(request, response, null, ex);
    return; // Muy importante: cortar aquí si el token falló
}

filterChain.doFilter(request, response);
(Fíjate también en el return; dentro del catch: sin ese return;, aunque el token fuera inválido se seguiría ejecutando el resto.)

2. ¿Por qué te salía AuthorizationDeniedException en POST /tests si el Bearer sí llegaba?
Como tu filtro está bien y el Bearer sí llega, en doFilterInternal solo pueden pasar 2 cosas en POST /tests:

Que token se esté quedando en null o que jwtAccessTokenService.validateToken(token) devuelva false en esa petición concreta (por ejemplo, si el token ha caducado entre el login y el POST, o si JwtAccessTokenService.TOKEN_PREFIX no tiene el espacio final "Bearer ").

Que POST /tests lance un error (400 / 500) en TestController/TestService y Spring haga un FORWARD a /error (y como OncePerRequestFilter no se vuelve a ejecutar en el FORWARD, el AuthorizationFilter lo ve sin autenticación si no tienes dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll() en SecurityConfig).

3. Añade este System.out.println justo antes de filterChain.doFilter para verlo al instante
Java
System.out.println("-> " + request.getMethod() + " " + request.getRequestURI()
        + " | token presente: " + StringUtils.hasText(token)
        + " | auth: " + SecurityContextHolder.getContext().getAuthentication());
Cuando lances POST /tests, mira qué línea exacta te sale en la consola:

Si sale token presente: true | auth: null, el problema está en validateToken(token) (caducado o firma).

Si sale token presente: false, revisa el Authorization que envía Angular o TOKEN_PREFIX.

Si sale POST /tests | token presente: true | auth: UsernamePasswordAuthenticationToken..., entonces el 403 NO lo provoca el filtro ni el token, sino un error posterior (FORWARD a /error o Invalid CORS request).

-> GET /etiquetas | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

-> POST /tests | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

Con esa salida de consola queda confirmado al 100% que tanto el token como la autenticación y el rol ROLE_ADMIN llegan perfectos en POST /tests:

Plaintext
-> POST /tests | token presente: true | auth: UsernamePasswordAuthenticationToken [... Username=admin@admin.com, ..., Authenticated=true, ..., Granted Authorities=[ROLE_ADMIN]]
Y por eso, no es un fallo del JWT ni de JwtAuthenticationFilter ni de TestController. Si aun así sale 403 AuthorizationDeniedException en AuthorizationFilter, solo ocurre cuando Spring Security hace un FORWARD o ERROR interno después de que POST /tests haya fallado (por un 400 de validación o un 500), y en ese segundo paso interno el AuthorizationFilter ve al usuario sin autenticar.

La solución definitiva en SecurityConfig.java
Añade dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll() al principio de tu authorizeHttpRequests (importando jakarta.servlet.DispatcherType):

Java
import jakarta.servlet.DispatcherType;
Java
.authorizeHttpRequests(auth -> auth
        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
        .requestMatchers("/error").permitAll()
        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
        .requestMatchers("/api/jwt/**").permitAll()
        .anyRequest().authenticated()
)
Con esa única línea, reinicia Spring Boot y vuelve a lanzar POST /tests. En lugar de taparlo con un 403, Spring te mostrará el error real (400 Bad Request si falla algún campo de CrearTestRequest o 500 con su traza en consola).

Pásame lo que te devuelva ahora y lo dejamos arreglado del todo.

package com.salesianos.dam.oposiciones.dto;



import jakarta.validation.Valid;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Size;



import java.util.List;

import java.util.Set;



public record CrearTestRequest(

@NotBlank(message = "El nombre del test es obligatorio")

@Size(max = 150, message = "El nombre no puede superar los 150 caracteres")

String nombre,



String descripcion,



@NotNull(message = "El id del creador es obligatorio")

Long creadorId,



Set<Long> etiquetaIds,



@NotEmpty(message = "El test debe incluir al menos una pregunta")

List<@Valid PreguntaTestRequest> preguntas

) {

}

Tu CrearTestRequest ahora está sintácticamente perfecto: ya has corregido el @Valid dentro de List<@Valid PreguntaTestRequest> preguntas, así que los WARN HV000271 desaparecerán.

Si tras añadir dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll() en tu SecurityConfig la petición POST /tests sigue fallando, revisa estos dos puntos en el JSON que envía Angular:

creadorId obligatorio: Tienes @NotNull en creadorId. Si el formulario de Angular ya no está enviando ese campo (o lo manda como null), la validación fallará con un 400 Bad Request ("El id del creador es obligatorio").

preguntas: Debe llegar como un array no vacío (@NotEmpty), y cada objeto dentro del array tiene que cumplir las validaciones de PreguntaTestRequest.

Pásame la respuesta JSON (o el código de estado 400/500) que te devuelve ahora POST /tests en la pestaña Red (Network) del navegador para ver exactamente qué campo o línea está fallando.

-> GET /etiquetas | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

-> POST /tests | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

Como GET /etiquetas y POST /tests están imprimiendo ambos token presente: true y Authenticated=true, ya tenemos descartado al 100% que el filtro JWT sea el culpable.

Si después de añadir .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll() en tu SecurityConfig sigue saliendo un 403, el problema está en el código de respuesta o excepción que se lanza justo después de entrar al controlador.

Para salir de dudas en 10 segundos y ver exactamente qué ocurre dentro de POST /tests, haz estas dos cosas:

En tu TestController.crearTest, pon una línea al principio:

Java
@PostMapping
public ResponseEntity<TestDetalleResponse> crearTest(@Valid @RequestBody CrearTestRequest request) {
    System.out.println(">>> ENTRANDO EN crearTest: " + request);
    TestDetalleResponse creado = testService.crearTest(request);
    URI location = URI.create("/tests/" + creado.id());
    return ResponseEntity.created(location).body(creado);
}
En tu SecurityConfig, asegúrate de haber reiniciado el servidor tras añadir:

Java
.dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
Cuando vuelvas a pulsar para crear el Test en Angular:

Si NO se imprime >>> ENTRANDO EN crearTest: significa que el error salta en el propio @Valid @RequestBody CrearTestRequest (por ejemplo, creadorId es null, o alguna pregunta de la lista no cumple las validaciones) o en CORS. En ese caso, mira en las DevTools del navegador (F12 -> Red -> tests -> Respuesta) qué código y mensaje JSON te devuelve ahora.

Si SÍ se imprime >>> ENTRANDO EN crearTest: el problema está dentro de testService.crearTest(request). Pégame lo que imprimió request y la excepción exacta que salga en consola.

-> POST /auth/login | token presente: false | auth: null

-> GET /etiquetas | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

-> GET /etiquetas | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

-> GET /tests | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

-> GET /etiquetas | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

-> POST /tests | token presente: true | auth: UsernamePasswordAuthenticationToken [Principal=org.springframework.security.core.userdetails.User [Username=admin@admin.com, Password=[PROTECTED], Enabled=true, AccountNonExpired=true, CredentialsNonExpired=true, AccountNonLocked=true, Granted Authorities=[ROLE_ADMIN]], Credentials=[PROTECTED], Authenticated=true, Details=WebAuthenticationDetails [RemoteIpAddress=127.0.0.1, SessionId=null], Granted Authorities=[ROLE_ADMIN]]

No se imprimió >>> ENTRANDO EN crearTest, lo que significa que la petición POST /tests ni siquiera está entrando al método crearTest de tu TestController.

Como el filtro JWT sí autentica correctamente (admin@admin.com, ROLE_ADMIN) y GET /tests y GET /etiquetas funcionan, el bloqueo está ocurriendo exactamente entre el JwtAuthenticationFilter y el TestController (antes de ejecutar tu método).

Aquí tienes la forma más rápida de saber qué está pasando exactamente en ese punto:

1. Revisa la pestaña Red (Network) del navegador (F12)
Haz clic en la petición POST /tests que falla y dime exactamente:

Código de estado (Status): ¿Sigue siendo 403, o ahora es 400 / 405 / 500?

Respuesta (Response): Copia y pega el JSON exacto que devuelve el servidor.

2. Activa el log de Spring Security (DEBUG) un momento
Añade esta línea en tu src/main/resources/application.properties y reinicia:

Properties
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.web=DEBUG
Al volver a lanzar POST /tests, la consola de Spring Boot te imprimirá exactamente qué filtro o regla está rechazando la petición (por ejemplo: Securing POST /tests, Invalid CORS request, MethodArgumentNotValidException, o Access Denied y el motivo exacto).

(Cuando ya lo arregles, borra esas dos líneas del application.properties para no llenar la consola de texto).

Pásame las 3 o 4 líneas que te salgan en consola alrededor de POST /tests (o la respuesta de la pestaña Red) y lo dejamos resuelto.

Es 400

¡Genial! Que ya sea 400 Bad Request es una gran noticia: significa que el problema de seguridad (403 / JWT / CORS / SecurityConfig) está completamente resuelto y ahora la petición sí llega al controlador, pero falla la validación o lectura del JSON (CrearTestRequest).

Para ver exactamente qué campo está fallando:

En las DevTools del navegador (F12 -> Red / Network), haz clic en la petición POST /tests (la de 400).

Mira las pestañas Respuesta (Response) y Carga útil (Payload) y pégame el JSON de ambas (con el de Respuesta bastará para ver qué validación ha saltado, por ejemplo si falta creadorId, algún campo de preguntas, o el formato de etiquetaIds).

En cuanto me pases ese JSON te digo al momento qué propiedad del DTO o del formulario de Angular hay que ajustar.

detail "Uno o más campos no son válidos"

status 400

title "Datos no válidos"

type "https://oposiciones.salesianos.edu/errores/validacion"

timestamp "2026-12-17T21:44:14.177535200Z"

errores [ {…}, {…} ]

0 { mensaje: "El id del creador es obligatorio", campo: "creadorId" }

1 { mensaje: "El test debe incluir al menos una pregunta", campo: "preguntas" }

¡Listo! Ya tienes el motivo exacto: la seguridad, el JWT y CORS ya funcionan a la perfección. Lo único que falla ahora es que el JSON que está enviando Angular en el POST /tests no incluye los dos campos obligatorios de tu CrearTestRequest:

creadorId → "El id del creador es obligatorio" (está llegando null o no se envía).

preguntas → "El test debe incluir al menos una pregunta" (está llegando vacío [], null o no se envía).

Cómo solucionarlo
Si quieres seguir enviando creadorId desde Angular:

Asegúrate de pasar el id del usuario logueado (puedes obtenerlo del AuthService o guardarlo al hacer login) en el objeto que envías en POST /tests.

Recomendación (más seguro con JWT):

En vez de confiar en un creadorId enviado desde el frontend, quítalo de CrearTestRequest (y de su validación @NotNull) y obtén el usuario creador directamente en el backend a partir del usuario autenticado (SecurityContextHolder o @AuthenticationPrincipal UserDetails en TestController). Así Angular no tiene que enviarlo ni nadie puede suplantar a otro creador.

Para preguntas:

Comprueba en el formulario de Angular que al pulsar "Crear Test" el array preguntas tenga al menos un elemento con los campos exactos que espera tu PreguntaTestRequest (preguntaId, puntuacion, orden).

Si quieres, pásame tu componente/servicio de Angular que hace el POST /tests y el record PreguntaTestRequest, y te lo dejo ajustado en un momento.