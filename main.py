import pyautogui
import keyboard
import time
import socket

# pyautogui == 0.9.54

fps = 0.1


# 서버 호스트와 포트를 설정합니다.
HOST = '0.0.0.0'  # 모든 인터페이스에서 접속을 허용합니다.
PORT = 12345      # 사용할 포트 번호입니다.

# 소켓을 생성하고 바인딩합니다.
server_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
server_socket.bind((HOST, PORT))
server_socket.listen(1)

print("서버가 시작되었습니다. 연결을 기다리는 중입니다...")
# 클라이언트 연결을 기다립니다.
conn, addr = server_socket.accept()
print(f"{addr}와 연결되었습니다.")


class _emotion_index :
    Angry = 'Angry'
    Disgust = 'Disgust'
    Fear = 'Fear'
    Happy = 'Happy'
    Sad = 'Sad'
    Surprise = 'Surprise'
    Neutral = 'Neutral'
emotion_index = _emotion_index()

def receive_sign() :
    data = conn.recv(1024)

    return data

def emotion_index_to_key(index) :
    if(index == emotion_index.Angry) :
        return 'a'
    elif(index == emotion_index.Disgust) :
        return 'd'
    elif(index == emotion_index.Fear) :
        return 'f'
    elif(index == emotion_index.Happy) :
        return 'h'
    elif(index == emotion_index.Sad) :
        return 's'
    elif(index == emotion_index.Surprise) :
        return 'S'
    elif(index == emotion_index.Neutral) :
        return 'n'
    else :
        return 'none'

print('start')

while(True) :
    receive = receive_sign().decode()
    


    if(not isinstance(receive,str)):
        time.sleep(fps)

        continue

    print(receive)
    pyautogui.typewrite(emotion_index_to_key(receive))

    if(keyboard.is_pressed('esc')) :
        break
    
    if(keyboard.is_pressed('p')) :
        while(True) :
            if(keyboard.is_pressed('s')) :
                break
            
            time.sleep(fps)

    time.sleep(fps)

print('end')

