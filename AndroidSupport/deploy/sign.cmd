jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore derek.keystore -signedjar MeasureMe-release-signed.apk MeasureMe-release-unsigned.apk measureme
Jarsigner -verify MeasureMe-release-signed.apk
\AndroidDev\adt-bundle-windows-x86_64-20131030\sdk\tools\zipalign -v 4 MeasureMe-release-signed.apk MeasureMe.apk
pause