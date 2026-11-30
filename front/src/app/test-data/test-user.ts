import { User } from '../core/models/user.interface';

export const USER: User = {
  id: 3,
  admin: false,
  email: 'test@test.fr',
  firstName: 'Firstname',
  lastName: 'Lastname',
  createdAt: new Date('10-10-2020'),
  updatedAt: new Date('11-11-2020'),
};
