export type StudentStatus = 'ativo' | 'formado' | 'evadido';

export interface Student {
  id: string;
  name: string;
  email: string;
  courseId: string;
  status: StudentStatus;
  progress: number;
  grade: number;
  attendance: number;
  engagementScore: number;
  lastLogin: string;
  avatar?: string;
}

export interface Course {
  id: string;
  name: string;
  instructor: string;
  totalStudents: number;
  completionRate: number;
  dropoutRate: number;
  averageGrade: number;
}
