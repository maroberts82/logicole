import {NamedData} from '../../../models/named-data.model';

export class TestService extends NamedData {

  constructor(obj?: any);
  constructor(obj?: TestService) {
    super();
    this.id = '123abc';
    this.name = "Test Service";
    this.parameters = ['123654', 'abd4f'];

  }

}

