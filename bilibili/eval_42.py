import subprocess
import os


def validate_task_42(result=None, device_id=None, backup_dir=None):
    """
    测试任务42: 只验证是否进入了个人资料页。
    不加入 init，仅用于手动测试 eval_4 中的操作部分是否能通过。
    """
    try:
        cmd_logcat = ['adb']
        if device_id:
            cmd_logcat.extend(['-s', device_id])
        cmd_logcat.extend(['logcat', '-d', '-s', 'BilibiliAutoTest:D'])

        log_result = subprocess.run(
            cmd_logcat,
            capture_output=True,
            text=True,
            timeout=10,
            encoding='utf-8',
            errors='ignore'
        )
        log_content = log_result.stdout

        return 'PROFILE_DATA_LOADED' in log_content

    except Exception:
        return False


if __name__ == '__main__':
    result = validate_task_42()
    print(result)
