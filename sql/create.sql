-- uppgift 1: Databas
drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor(
    id int primary key auto_increment,
    name varchar(255) not null,
    phone varchar(20) not null
);

create table workout_class(
    id int primary key auto_increment,
    name varchar (255) not null,
    weekday varchar(10) not null,
    start_time time not null,
    max_spots int not null check (max_spots>0),
    instructor_id int not null,
    foreign key (instructor_id) references instructor(id)
);

-- Uppgift 2: Testdata
insert into instructor (name, phone)
values ('Max Payne', '0702123456'),
       ('Anita Workout','0730123456');

select * from instructor;

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Pilates','Monday', '09:00:00', 15, 2),
       ('Yoga', 'Monday', '13:30:00', 12, 2),
       ('Kickboxing', 'Wednesday', '10:00:00', 20, 2),
       ('Qi gong', 'Friday', '17:00:00', 25, 2);

select * from workout_class;

-- Uppgift 3c Group by antal pass per instruktör

select instructor.name, count(workout_class.id) as antal_pass
from instructor
left join workout_class on instructor.id = workout_class.instructor_id
group by instructor.id, instructor.name;

-- Uppgift 3d instruktörer utan pass (left join)
select instructor.name
from instructor
left join workout_class on instructor.id = workout_class.instructor_id
where workout_class.id is null;