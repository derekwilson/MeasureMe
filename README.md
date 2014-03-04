Measure Me

MeasureMe is a low friction personal measurement tool. It can be used up easily create a diary of subjective measurements such as pain, energy and sleep quality. 

MeasureMeAndroid - A native java app for Android devices

This is an eclipse project you will need to install ADT bundle from here

http://developer.android.com/sdk/index.html

ANT is used to control the build configuration you can get ANT from here

https://ant.apache.org/bindownload.cgi

To switch configurations type (this will rewrite the templated files only)

ant config_dev
or
ant config_prod 

To perform the builds you can type

ant dev
or 
ant prod

(for prod builds you will need to supply your own keystore details in ant.properties)



 