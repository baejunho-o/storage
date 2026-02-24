import pygame
import sys
import random

# Pygame 초기화
pygame.init()

# 화면 설정
SCREEN_WIDTH = 800
SCREEN_HEIGHT = 600
screen = pygame.display.set_mode((SCREEN_WIDTH, SCREEN_HEIGHT))
pygame.display.set_caption("블록 부수기 게임")

# 색상 설정
WHITE = (255, 255, 255)
BLACK = (0, 0, 0)
BLUE = (0, 0, 255)
RED = (255, 0, 0)

# 공 설정
ball_size = 20
ball_speed = [3, 3]
ball_rect = pygame.Rect(SCREEN_WIDTH // 2, SCREEN_HEIGHT // 2, ball_size, ball_size)

# 패들 설정
paddle_width = 100
paddle_height = 10
paddle_speed = 6
paddle_rect = pygame.Rect((SCREEN_WIDTH - paddle_width) // 2, SCREEN_HEIGHT - 50, paddle_width, paddle_height)

# 블록 설정
block_width = 75
block_height = 20
blocks = []
for i in range(6):
    for j in range(8):
        block_rect = pygame.Rect(j * (block_width + 10) + 35, i * (block_height + 10) + 30, block_width, block_height)
        blocks.append(block_rect)

# 게임 루프
clock = pygame.time.Clock()
running = True

while running:
    for event in pygame.event.get():
        if event.type == pygame.QUIT:
            running = False

    # 공 이동
    ball_rect.x += ball_speed[0]
    ball_rect.y += ball_speed[1]

    # 공 벽 충돌
    if ball_rect.left <= 0 or ball_rect.right >= SCREEN_WIDTH:
        ball_speed[0] = -ball_speed[0]
    if ball_rect.top <= 0:
        ball_speed[1] = -ball_speed[1]
    if ball_rect.bottom >= SCREEN_HEIGHT:
        running = False

    # 패들 이동
    keys = pygame.key.get_pressed()
    if keys[pygame.K_LEFT] and paddle_rect.left > 0:
        paddle_rect.x -= paddle_speed
    if keys[pygame.K_RIGHT] and paddle_rect.right < SCREEN_WIDTH:
        paddle_rect.x += paddle_speed

    # 패들 충돌
    if ball_rect.colliderect(paddle_rect):
        ball_speed[1] = -ball_speed[1]

    # 블록 충돌
    for block in blocks[:]:
        if ball_rect.colliderect(block):
            ball_speed[1] = -ball_speed[1]
            blocks.remove(block)

    # 화면 그리기
    screen.fill(BLACK)
    pygame.draw.ellipse(screen, BLUE, ball_rect)
    pygame.draw.rect(screen, WHITE, paddle_rect)
    for block in blocks:
        pygame.draw.rect(screen, RED, block)
    pygame.display.flip()

    clock.tick(60)

pygame.quit()
sys.exit()
