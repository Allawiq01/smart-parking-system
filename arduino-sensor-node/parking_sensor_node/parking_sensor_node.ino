#include <SPI.h>
#include <Ethernet.h>

const int photoResistorOne = A0;
const int photoResistorTwo = A1;
const int photoResistorThree = A2;
const int photoResistorFour = A3;

const int digitalPinFour = 4;
const int digitalPinOne = 7;
const int digitalPinTwo = 6;
const int digitalPinThree = 5;

const int lightLevel = 700;

byte mac[] = { 0xDE, 0xAD, 0xBE, 0xEF, 0xFE, 0xED }; // Random MAC
IPAddress ip(192, 168, 1, 177); // Arduino IP
IPAddress server(192, 168, 1, 10); // PC's IP

EthernetClient client;

void setup() {
  Serial.begin(9600);

  pinMode(photoResistorOne, INPUT);
  pinMode(photoResistorTwo, INPUT);
  pinMode(photoResistorThree, INPUT);
  pinMode(photoResistorFour, INPUT);

  pinMode(digitalPinOne, OUTPUT);
  pinMode(digitalPinTwo, OUTPUT);
  pinMode(digitalPinThree, OUTPUT);
  pinMode(digitalPinFour, OUTPUT);

  digitalWrite(digitalPinOne, LOW);
  digitalWrite(digitalPinTwo, LOW);
  digitalWrite(digitalPinThree, LOW);
  digitalWrite(digitalPinFour, LOW);

  Ethernet.begin(mac, ip);
  delay(1000); // Initialize ethernet

  if (client.connect(server, 8887)) {
    Serial.println("Connected to parking server");
  } else {
    Serial.println("Could not connect to parking server");
  }
}

void loop() {
  int lightValueOne = analogRead(photoResistorOne);
  int lightValueTwo = analogRead(photoResistorTwo);
  int lightValueThree = analogRead(photoResistorThree);
  int lightValueFour = analogRead(photoResistorFour);

  bool occupiedOne = lightValueOne < lightLevel;
  bool occupiedTwo = lightValueTwo < lightLevel;
  bool occupiedThree = lightValueThree < lightLevel;
  bool occupiedFour = lightValueFour < lightLevel;

  digitalWrite(digitalPinOne, occupiedOne ? HIGH : LOW);
  digitalWrite(digitalPinTwo, occupiedTwo ? HIGH : LOW);
  digitalWrite(digitalPinThree, occupiedThree ? HIGH : LOW);
  digitalWrite(digitalPinFour, occupiedFour ? HIGH : LOW);

  sendParkingSpot(1, occupiedOne);
  sendParkingSpot(2, occupiedTwo);
  sendParkingSpot(3, occupiedThree);
  sendParkingSpot(4, occupiedFour);

  delay(1000);
}

void sendParkingSpot(int id, bool isOccupied) {
  String json = "{";
  json += "\"id\": " + String(id) + ",";
  json += "\"isOccupied\": " + String(isOccupied ? "true" : "false");
  json += "}";

  client.println(json);
  client.setTimeout(100);
  String response = client.readStringUntil('\n');
  response.trim();

  if (response == "ok") {
    Serial.println("Server svarade OK");
  } else {
    Serial.print("Oväntat svar från servern: ");
    Serial.println(response);
  }
}
