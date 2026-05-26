"""Insert w_c** circle FrameLayouts into widget_calendar.xml (app-aligned layout)."""
from pathlib import Path

path = Path(__file__).resolve().parents[1] / "app/src/main/res/layout/widget_calendar.xml"
text = path.read_text(encoding="utf-8")

for row in range(6):
    for col in range(7):
        mark = f"w_m{row}{col}"
        circle = f"w_c{row}{col}"
        number = f"w_n{row}{col}"
        old = (
            f'                <FrameLayout\n'
            f'                    android:id="@+id/{mark}"\n'
            f'                    android:layout_width="@dimen/widget_day_mark_size"\n'
            f'                    android:layout_height="@dimen/widget_day_mark_size"\n'
            f'                    android:layout_gravity="center">\n'
            f'                    <TextView\n'
            f'                        android:id="@+id/{number}"'
        )
        new = (
            f'                <FrameLayout\n'
            f'                    android:id="@+id/{mark}"\n'
            f'                    android:layout_width="@dimen/day_mark_size"\n'
            f'                    android:layout_height="@dimen/day_mark_size"\n'
            f'                    android:layout_gravity="center">\n'
            f'                    <FrameLayout\n'
            f'                        android:id="@+id/{circle}"\n'
            f'                        android:layout_width="@dimen/today_circle_size"\n'
            f'                        android:layout_height="@dimen/today_circle_size"\n'
            f'                        android:layout_gravity="center">\n'
            f'                    <TextView\n'
            f'                        android:id="@+id/{number}"'
        )
        if old not in text:
            raise SystemExit(f"missing block for {mark}")
        text = text.replace(old, new, 1)

        close_old = (
            f'                        android:gravity="center" />\n'
            f'                </FrameLayout>\n'
            f'            </FrameLayout>\n'
            f'            <FrameLayout android:id="@+id/w_d'
        )
        close_new = (
            f'                        android:gravity="center" />\n'
            f'                    </FrameLayout>\n'
            f'                </FrameLayout>\n'
            f'            </FrameLayout>\n'
            f'            <FrameLayout android:id="@+id/w_d'
        )
        # Only replace first occurrence per cell - risky with close_old pattern

text = text.replace('style="@style/WidgetDayNumber"', 'style="@style/CalendarDayNumber"')

# Close circle FrameLayout: after each TextView closing in w_m blocks
for row in range(6):
    for col in range(7):
        needle = f'android:id="@+id/w_n{row}{col}"'
        idx = text.find(needle)
        if idx < 0:
            raise SystemExit(f"missing {needle}")
        end = text.find("android:gravity=\"center\" />", idx)
        if end < 0:
            raise SystemExit(f"missing gravity close for w_n{row}{col}")
        end += len('android:gravity="center" />')
        snippet = text[end : end + 80]
        if snippet.lstrip().startswith("</FrameLayout>\n                    </FrameLayout>"):
            continue
        if not snippet.lstrip().startswith("</FrameLayout>"):
            raise SystemExit(f"unexpected after w_n{row}{col}: {snippet!r}")
        text = (
            text[:end]
            + '\n                    </FrameLayout>'
            + text[end:]
        )

path.write_text(text, encoding="utf-8")
print(f"patched {path.name}")
