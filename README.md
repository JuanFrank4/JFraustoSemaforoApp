# JFraustoSemaforoApp
On this little project, an Arduino with a HC-05 Bluetooth module will connect to Android via Bluetooth, so the user can toggle the three LEDs of a traffic light.

the pinout is described as follows:

pin 5 -> Red LED

pin 6 -> Yellow LED

pin 7 -> Green LED

pin 10 -> TXD

pin 11 -> RXD

The commands sent by the Android device are the following:

0 -> Turns off all LEDs

1 -> Turns on green LED

2 -> Turns off green LED

3 -> Turns on yellow LED

4 -> Turns off yellow LED

5 -> Turns on red LED

6 -> Turns off red LED
