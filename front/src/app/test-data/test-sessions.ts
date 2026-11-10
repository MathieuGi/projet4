import { Session } from '../core/models/session.interface';

export const TEST_SESSIONS: Session[] = [
  {
    id: 1,
    name: 'Session 1',
    description: 'Description 1',
    date: new Date('10/10/2010'),
    teacher_id: 1,
    users: [],
  },
  {
    id: 2,
    name: 'Session 2',
    description: 'Description 2',
    date: new Date('10/10/2010'),
    teacher_id: 2,
    users: [1, 2],
  },
];
