import React from 'react'
import { useState, useEffect } from 'react';    

function CourseForThisSemester() {

    const coursesFromData = [
        {
            code: "web001",
            title: "Full Stack Developer",
            instructor: "John Doe"
        },
        {
            code: "web002",
            title: "React Developer",
            instructor: "Jane Smith"
        },

        {
            code: "web003",
            title: "Java for Back End",
            instructor: "Jada Smith"
        },

        {
            code: "web004",
            title: "Python for Data Science",
            instructor: "Mike Johnson"
        }
    ];


    const [courses, setCourses] = useState([]);

    useEffect(() => {
        setCourses(coursesFromData);
    }, []);

  return (
    <div>
        <h1>Courses for This Semester</h1>
        <table>
            <thead>
                <tr>
                    <th>Code</th>
                    <th>Title</th>
                    <th>Instructor</th>
                </tr>
            </thead>
            <tbody>
                {courses.map((course) => (
                    <tr key={course.code}>
                        <td>{course.code}</td>
                        <td>{course.title}</td>
                        <td>{course.instructor}</td>
                    </tr>
                ))}
            </tbody>
        </table>
    </div>
  )
}

export default CourseForThisSemester
