import { create } from 'zustand';
import type { Student, Course } from '../types';
import { educationApi } from '../services/educationApi';

interface DataState {
  students: Student[];
  courses: Course[];
  loading: boolean;
  globalSearchTerm: string;
  hydrateFromApi: () => Promise<void>;
  setGlobalSearchTerm: (term: string) => void;
  addStudent: (student: Omit<Student, 'id' | 'avatar' | 'lastLogin' | 'engagementScore' | 'progress' | 'grade' | 'attendance'>) => Promise<void>;
  deleteStudent: (id: string) => Promise<void>;
}

export const useDataStore = create<DataState>((set) => ({
  students: [],
  courses: [],
  loading: false,
  globalSearchTerm: '',
  hydrateFromApi: async () => {
    set({ loading: true });
    try {
      const [students, courses] = await Promise.all([educationApi.getStudents(), educationApi.getCourses()]);
      set({ students, courses, loading: false });
    } catch {
      set({ loading: false });
    }
  },
  setGlobalSearchTerm: (term) => set({ globalSearchTerm: term }),
  addStudent: async (studentData) => {
    const created = await educationApi.createStudent(studentData);
    set((state) => {
      const updatedCourses = state.courses.map((course) =>
        course.id === studentData.courseId
          ? { ...course, totalStudents: course.totalStudents + 1 }
          : course
      );
      return {
        students: [created, ...state.students],
        courses: updatedCourses
      };
    });
  },
  deleteStudent: async (id) => {
    await educationApi.deleteStudent(id);
    set((state) => {
      const student = state.students.find((item) => item.id === id);
      if (!student) {
        return state;
      }
      const updatedCourses = state.courses.map((course) =>
        course.id === student.courseId
          ? { ...course, totalStudents: Math.max(0, course.totalStudents - 1) }
          : course
      );
      return {
        students: state.students.filter((item) => item.id !== id),
        courses: updatedCourses
      };
    });
  }
}));
