import csv
import pymysql
import os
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
with open('学号姓名汇总.csv', mode='r', encoding='utf-8') as file:
    reader = csv.DictReader(file)
    for idx, row in enumerate(reader, start=1):
        print(f'第{idx}行数据：{row}')
        password = row.get('password') or '$2a$10$i.BguBwDycmAWgedZ/QxYO1H3XhXgvPm0qRsCAMTaAojHhQ4.1.du'
        stdno = row.get('stdno') or f'stdno'
        username = row.get('name') or f'name'
        real_name = row.get('name') or f'name'
        avatar = row.get('avatar') or None

        sql = """
        INSERT INTO student (stdno, username, password, real_name, avatar, created_at)
        VALUES (%s, %s, %s, %s, %s, NOW())
        ON DUPLICATE KEY UPDATE
            username = VALUES(username),
            real_name = VALUES(real_name),
            avatar = VALUES(avatar)
        """
        cursor.execute(sql, (stdno, username, password, real_name, avatar))

conn.commit()
cursor.close()
conn.close()

print("批量导入完成！")
print("导出数据中")
os.system('mysql -u root -p HMAP < student_data.sql')
print("导出数据完成")