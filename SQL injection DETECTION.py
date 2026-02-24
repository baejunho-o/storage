import numpy as np
from sklearn.svm import OneClassSVM as OCS
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, precision_score, recall_score, f1_score
import random
from mpl_toolkits.mplot3d import Axes3D
import matplotlib.pyplot as plt

def generate_data():
    normal_login_try_min = 1
    normal_login_try_max = 5

    normal_error_min = 0
    normal_error_max = 2

    normal_input_length_min = 3
    normal_input_length_max = 20

    num_normal_data = 500

    odd_login_try_min = 6
    odd_login_try_max = 25

    odd_error_min = 3
    odd_error_max = 5

    odd_input_length_min = 21
    odd_input_length_max = 50

    num_odd_data = 25

    normal_data = []
    odd_data = []

    for i in range(num_normal_data):
        x = int(random.uniform(normal_login_try_min, normal_login_try_max + 1))
        y = int(random.uniform(normal_error_min, normal_error_max + 1))
        z = int(random.uniform(normal_input_length_min, normal_input_length_max + 1))
        normal_data.append((x, y, z))
    
    for i in range(num_odd_data):
        x = int(random.uniform(odd_login_try_min, odd_login_try_max + 1))
        y = int(random.uniform(odd_error_min, odd_error_max + 1))
        z = int(random.uniform(odd_input_length_min, odd_input_length_max + 1))
        odd_data.append((x, y, z))

    data = np.concatenate([normal_data, odd_data])
    return np.array(normal_data), np.array(odd_data), data

def plot_data(normal_data, odd_data, checking_data):
    fig = plt.figure(figsize=(10, 7))
    ax = fig.add_subplot(111, projection='3d')
    
    ax.scatter(normal_data[:, 0], normal_data[:, 1], normal_data[:, 2], c='blue', label='Normal Data')
    ax.scatter(odd_data[:, 0], odd_data[:, 1], odd_data[:, 2], c='red', label='Odd Data')
    ax.scatter(checking_data[0][0], checking_data[0][1], checking_data[0][2], c='green', label='Checking Data',s=200)
    
    ax.set_xlabel('Login Try')
    ax.set_ylabel('Error Number')
    ax.set_zlabel('Input Length')
    plt.legend()
    plt.title("SQL Injection Detection")
    plt.show()

def train_and_evaluate_ocsvm(normal_data, odd_data, data, checking_data):
    # 라벨 생성 (정상 데이터: 1, 이상치 데이터: -1)
    labels = np.concatenate([np.ones(len(normal_data)), -1 * np.ones(len(odd_data))])
    
    # 데이터 전처리
    scaler = StandardScaler()
    data_scaled = scaler.fit_transform(data)
    
    # 데이터 분할
    X_train, X_test, y_train, y_test = train_test_split(data_scaled, labels, test_size=0.2, random_state=42)
    
    # 모델 학습
    ocsvm = OCS(kernel='rbf', gamma='auto', nu=0.05)
    ocsvm.fit(X_train[y_train == 1])  # 정상 데이터만을 사용하여 학습
    
    # 예측
    train_predictions = ocsvm.predict(X_train)
    test_predictions = ocsvm.predict(X_test)
    
    # 성능 평가
    train_accuracy = accuracy_score(y_train, train_predictions)
    train_precision = precision_score(y_train, train_predictions, pos_label=1)
    train_recall = recall_score(y_train, train_predictions, pos_label=1)
    train_f1 = f1_score(y_train, train_predictions, pos_label=1)
    
    test_accuracy = accuracy_score(y_test, test_predictions)
    test_precision = precision_score(y_test, test_predictions, pos_label=1)
    test_recall = recall_score(y_test, test_predictions, pos_label=1)
    test_f1 = f1_score(y_test, test_predictions, pos_label=1)
    
    # 결과 출력
    print(f"Train Accuracy: {train_accuracy:.2f}")
    print(f"Train Precision: {train_precision:.2f}")
    print(f"Train Recall: {train_recall:.2f}")
    print(f"Train F1 Score: {train_f1:.2f}")
    
    print(f"Test Accuracy: {test_accuracy:.2f}")
    print(f"Test Precision: {test_precision:.2f}")
    print(f"Test Recall: {test_recall:.2f}")
    print(f"Test F1 Score: {test_f1:.2f}")
    
    # 새로운 데이터 예측
    checking_data_scaled = scaler.transform(checking_data)
    prediction = ocsvm.predict(checking_data_scaled)
    
    if prediction == 1:
        print("No Threats Detected")
    else:
        print("Warning: SQL Injection Detected")
    
    plot_data(normal_data, odd_data, checking_data)

# 데이터 생성
normal_data, odd_data, data = generate_data()
checking_data = np.array([(15,3,30)])  # 입력 데이터(로그인시도, 오류발생 횟수, 문자열 길이)

# 모델 학습 및 평가
train_and_evaluate_ocsvm(normal_data, odd_data, data, checking_data)