import type { Course, Student, StudentStatus } from '../types';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

type ApiResponse<T> = {
  success: boolean;
  data: T;
  message?: string;
};

type PageResponse<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
};

type StudentApiModel = {
  id: number;
  name: string;
  email: string;
  courseId: number;
  courseName: string;
  status: 'ATIVO' | 'FORMADO' | 'EVADIDO';
  progress: number;
  grade: number;
  attendance: number;
  engagementScore: number;
  lastLogin: string;
  avatar?: string;
};

type CourseApiModel = {
  id: number;
  name: string;
  instructor: string;
  totalStudents: number;
  completionRate: number;
  dropoutRate: number;
  averageGrade: number;
};

const statusMapToFrontend: Record<StudentApiModel['status'], StudentStatus> = {
  ATIVO: 'ativo',
  FORMADO: 'formado',
  EVADIDO: 'evadido'
};

const statusMapToBackend: Record<StudentStatus, StudentApiModel['status']> = {
  ativo: 'ATIVO',
  formado: 'FORMADO',
  evadido: 'EVADIDO'
};

const request = async <T>(path: string, options?: RequestInit): Promise<T> => {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(options?.headers ?? {})
    }
  });
  if (!response.ok) {
    throw new Error(`Erro HTTP ${response.status}`);
  }
  const body = await response.json() as ApiResponse<T>;
  if (!body.success) {
    throw new Error(body.message ?? 'Falha na requisição');
  }
  return body.data;
};

const toStudent = (student: StudentApiModel): Student => ({
  id: String(student.id),
  name: student.name,
  email: student.email,
  courseId: String(student.courseId),
  status: statusMapToFrontend[student.status],
  progress: student.progress,
  grade: student.grade,
  attendance: student.attendance,
  engagementScore: student.engagementScore,
  lastLogin: student.lastLogin,
  avatar: student.avatar
});

const toCourse = (course: CourseApiModel): Course => ({
  id: String(course.id),
  name: course.name,
  instructor: course.instructor,
  totalStudents: course.totalStudents,
  completionRate: course.completionRate,
  dropoutRate: course.dropoutRate,
  averageGrade: course.averageGrade
});

export const educationApi = {
  async getStudents(): Promise<Student[]> {
    const page = await request<PageResponse<StudentApiModel>>('/api/v1/students?page=0&size=200&sort=id,desc');
    return page.content.map(toStudent);
  },
  async getCourses(): Promise<Course[]> {
    const courses = await request<CourseApiModel[]>('/api/v1/courses');
    return courses.map(toCourse);
  },
  async createStudent(input: Omit<Student, 'id' | 'lastLogin' | 'engagementScore' | 'progress' | 'grade' | 'attendance'>): Promise<Student> {
    const payload = {
      name: input.name,
      email: input.email,
      courseId: Number(input.courseId),
      status: statusMapToBackend[input.status],
      progress: 0,
      grade: 0,
      attendance: 0,
      engagementScore: 0,
      avatar: input.avatar
    };
    const created = await request<StudentApiModel>('/api/v1/students', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    return toStudent(created);
  },
  async deleteStudent(id: string): Promise<void> {
    await request<null>(`/api/v1/students/${id}`, { method: 'DELETE' });
  }
};
