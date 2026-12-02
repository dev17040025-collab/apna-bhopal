
/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

LOCK TABLES `city` WRITE;
/*!40000 ALTER TABLE `city` DISABLE KEYS */;
INSERT INTO `city` VALUES (1,_binary '','Bhopal','bhopal','Madhya Pradesh');
/*!40000 ALTER TABLE `city` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `area` WRITE;
/*!40000 ALTER TABLE `area` DISABLE KEYS */;
INSERT INTO `area` VALUES (2,'Arera Colony',1),(11,'Ayodhya Bypass',1),(6,'Bairagarh',1),(12,'Bittan Market',1),(10,'Govindpura',1),(5,'Hoshangabad Road',1),(8,'Indrapuri',1),(4,'Kolar Road',1),(1,'MP Nagar',1),(3,'New Market',1),(9,'Old Bhopal',1),(7,'Shahpura',1);
/*!40000 ALTER TABLE `area` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,_binary '','🍴','Restaurants & Food','restaurants'),(2,_binary '','🛍️','Shopping','shopping'),(3,_binary '','➕','Healthcare','healthcare'),(4,_binary '','💄','Beauty & Salon','beauty'),(5,_binary '','🏠','Real Estate','real-estate'),(6,_binary '','🚗','Automobile','automobile'),(7,_binary '','🎓','Education','education'),(8,_binary '','🛠️','Home Services','home-services'),(9,_binary '','💼','Professional Services','professional'),(10,_binary '','🏦','Finance & Insurance','finance'),(11,_binary '','💻','Digital & IT','digital-it');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

