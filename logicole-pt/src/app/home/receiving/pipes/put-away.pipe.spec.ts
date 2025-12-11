import { PutAwayPipe } from './put-away.pipe';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';


describe('PutAwayPipe', () => {
  it('create an instance', () => {
    const pipe = new PutAwayPipe(new FilterOnPipe());
    expect(pipe).toBeTruthy();
  });
});
