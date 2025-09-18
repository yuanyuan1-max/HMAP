import csv
import pymysql

# MySQL 连接配置
conn = pymysql.connect(
    host='localhost',
    user='root',
    password='root',
    database='HMAP',
    charset='utf8mb4'
)
cursor = conn.cursor()

# 打开 CSV 文件
with open('output.csv', mode='r', encoding='utf-8') as file:
    reader = csv.DictReader(file)
    for idx, row in enumerate(reader, start=1):
        username = row.get('name') or f'name'
        password = row.get('password') or '$2a$10$i.BguBwDycmAWgedZ/QxYO1H3XhXgvPm0qRsCAMTaAojHhQ4.1.du'
        teacher_no = row.get('teacher_no') or f'teacher{idx}'
        name = row.get('name') or f'name'
        avatar = row.get('avatar') or None

        sql = """
        INSERT INTO teacher (username, password, teacher_no, name, avatar, created_at)
        VALUES (%s, %s, %s, %s, %s, NOW())
        """
        cursor.execute(sql, (username, password, teacher_no, name, avatar))

conn.commit()
cursor.close()
conn.close()

print("批量导入完成！")
