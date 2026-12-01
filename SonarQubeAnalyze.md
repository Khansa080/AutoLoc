# Impact Faible
* Remove this unused import 'org.springframework.transaction.annotation.Transactional'. [java:S1128]
* Explicitly specify the time zone by passing a ZoneId or a Clock to the .now() method. [java:S8688]
# Impact Moyen
* Rename this generic name to match the regular expression '^[A-Z][0-9]?$'. [java:S119]
* Replace this use of System.out by a logger. [java:S106]
* Rename this bean to match the regular expression '^[a-z][a-zA-Z0-9]*$'. [java:S6830]
# Impact Important
* File path "java\tn\esprit\autoloc\web.mapper" should match package name "tn.esprit.autoloc.web.mapper". Move the file or change the package name(Do not use dots in directory names). [java:S1598]
* Add at least one assertion to this test case. [java:S2699]
* Make sure this database password gets changed and removed from the code. [secrets:S6703]