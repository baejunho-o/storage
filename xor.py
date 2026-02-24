import serial
import time

# 시리얼 포트와 보드레이트 설정
ser = serial.Serial('COM5', 9600, timeout=1)  # 'COM5'를 아두이노가 연결된 포트로 변경하세요

def read_arduino():
    try:
        # 시리얼 포트에서 한 줄 읽기
        line = ser.readline().decode('utf-8').strip()
        if line:
            print(f"수신: {line}")

            # 데이터를 파싱하여 필요한 값 추출 (예: 온도와 습도)
            if "humidity:" in line and "temperature:" in line:
                parts = line.split('\t')
                humidity_str = parts[0].split(': ')[1].strip(' %')
                temperature_str = parts[1].split(': ')[1].strip(' °C')
                
                humidity = float(humidity_str)
                temperature = float(temperature_str)
                
                # 읽은 데이터 처리
                print(f"습도: {humidity}% 온도: {temperature}°C")
                return humidity, temperature
    except Exception as e:
        print(f"오류: {e}")
    return None, None

def xor_encrypt(humidity, temperature):
    humidity_int = int(humidity * 100)  # 소수점을 처리하기 위해 100을 곱함
    temperature_int = int(temperature * 100)

    humidity_binary = format(humidity_int, 'b')
    temperature_binary = format(temperature_int, 'b')

    print(f"원래 온도 (이진수): {temperature_binary}")
    print(f"원래 습도 (이진수): {humidity_binary}")

    max_tem = 2**len(temperature_binary)
    max_hum = 2**len(humidity_binary)

    print(f"온도 보안키를 입력하세요 (0부터 {max_tem - 1} 사이의 정수):")
    key_tem = int(input())
    print(f"습도 보안키를 입력하세요 (0부터 {max_hum - 1} 사이의 정수):")
    key_hum = int(input())

    encrypted_tem = temperature_int ^ key_tem
    encrypted_hum = humidity_int ^ key_hum

    encrypted_tem_binary = format(encrypted_tem, 'b')
    encrypted_hum_binary = format(encrypted_hum, 'b')

    print(f"암호화된 온도 (이진수): {encrypted_tem_binary}")
    print(f"암호화된 습도 (이진수): {encrypted_hum_binary}")

    return key_tem, key_hum, encrypted_tem, encrypted_hum

def xor_decrypt(key_tem, key_hum, encrypted_tem, encrypted_hum):
    decrypted_tem = encrypted_tem ^ key_tem
    decrypted_hum = encrypted_hum ^ key_hum

    decrypted_tem = decrypted_tem / 100.0  # 소수점 복원
    decrypted_hum = decrypted_hum / 100.0

    print(f"복호화된 온도: {decrypted_tem}°C")
    print(f"복호화된 습도: {decrypted_hum}%")

if __name__ == "__main__":
    # 아두이노가 초기화될 시간을 잠시 기다림
    time.sleep(2)
    
    while True:
        humidity, temperature = read_arduino()
        if humidity is not None and temperature is not None:
            key_tem, key_hum, encrypted_tem, encrypted_hum = xor_encrypt(humidity, temperature)
            xor_decrypt(key_tem, key_hum, encrypted_tem, encrypted_hum)
            break
        else:
            print("온도와 습도를 읽어올 수 없습니다. 다시 시도합니다.")
            time.sleep(2)