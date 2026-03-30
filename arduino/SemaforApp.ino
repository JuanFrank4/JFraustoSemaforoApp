#include <SoftwareSerial.h>

#define G 7
#define Y 6
#define R 5

unsigned char data = 0;
SoftwareSerial rick(10,11);

void setup() {
  // put your setup code here, to run once:
  pinMode(G, OUTPUT);
  pinMode(Y, OUTPUT);
  pinMode(R, OUTPUT);

  Serial.begin(9600);
  rick.begin(9600);

}

void loop() {
  if(rick.available()){
    data = rick.read();
    Serial.write(data);
  }
  switch(data){
    case '0':
      digitalWrite(R, 0);
      digitalWrite(Y, 0);
      digitalWrite(G, 0);
      break;
    case '1':
      digitalWrite(G, 1);
      break;
    case '2':
      digitalWrite(G, 0);
      break;
    case '3':
      digitalWrite(Y, 1);
      break;
    case '4':
      digitalWrite(Y, 0);
      break;
    case '5':
      digitalWrite(R, 1);
      break;
    case '6':
      digitalWrite(R, 0);
    default: break;
  }
}
