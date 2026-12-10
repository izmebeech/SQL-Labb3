# Inlämning 3 – JPA-CRUD
## Uppgift 3 – SQL-frågor

### 3a – Pass en viss veckodag, sorterade på starttid
```sql
select * from workout_class
where weekday = 'Monday'
order by start_time;
```

**Resultat:** 2 rader.

| id | name | weekday | start\_time | max\_spots | instructor\_id |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Pilates | Monday | 09:00:00 | 15 | 2 |
| 2 | Yoga | Monday | 13:30:00 | 12 | 2 |

### 3b – Pass med instruktörens namn

```sql 
select workout_class.name, instructor.name
from workout_class
join instructor
on workout_class.instructor_id = instructor.id;
```

| name | name |
| :--- | :--- |
| Pilates | Anita Workout |
| Yoga | Anita Workout |
| Kickboxing | Anita Workout |
| Qi gong | Anita Workout |


