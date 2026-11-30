import { SessionInformation } from '../core/models/sessionInformation.interface';

export const TEST_SESSION_INFORMATION: SessionInformation = {
  token: 'token',
  type: 'Bearer',
  id: 1,
  username: 'user@test.fr',
  firstName: 'Firstname',
  lastName: 'Lastname',
  admin: false,
};
