# Deployment of the Smile library in Wildfly

Create a directory `modules/system/layers/base/org/smile/main` in the Wildfly installation directory. Copy
the `smile.jar` file from the `lib` directory of the Smile library into this directory. Copy the file `module.xml`
in the same directory.

THe maven pom.xml contains a reference to the smile wrapper library jsmile-<version>.jar. Locate the file in the
Maven repository and copy the file `jsmile-<version>.jar` into the same directory. Modify the module.xml if you use a
different version of the jsmile library.

When building tha application Maven will download the native library for the platform you are building on. For any
platform you have to lookup the native library in the Maven repository and copy it to Wildfly configuration directory.
For Windows it is called jsmile.dll, for Linux it is called libjsmile.so. For MacOS it is (probably, not
verified) called libjsmile.dylib.

Copy your license file to jsmile.properties. Format it as a Java properties file according the provided example. Copy
this file also to the Wildfly configuration folder.

Your a re ready to start Wildfly now.

The Smile library is loaded when you open the Device Registration page. When your Smile configuration is invalid or
when your license is expired, the application server will crash. A bit drastic, but unfortunate. The crash is caused
by the BayesFusion native library. 