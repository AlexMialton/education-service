import http from 'k6/http';
import { check } from 'k6';
import { Trend, Counter } from 'k6/metrics';
import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';

export const successCount = new Counter('successful_requests');
export const failCount = new Counter('failed_requests');
export const responseTime = new Trend('response_time');


export const options = {
    scenarios: {
        create_education: {
            executor: 'ramping-arrival-rate',
            startRate: 10,
            timeUnit: '1s',
            preAllocatedVUs: 10,
            stages: [
                { target: 50, duration: '30s' }, //10 -> 50 (rps) during 30s (ramp up)
                { target: 50, duration: '30s' }, //50 -> 50 (rps) during 30s (plateau)
                { target: 10, duration: '30s' }, //50 -> 10 (rps) during 30s (ramp down)
            ]
        }
    },
};

const url = 'http://localhost:8080/api/v1/education/request';
const headers = { 'Content-Type': 'application/json' };

export default function () {
    const payload = JSON.stringify({
        name: 'Ivan',
        surname: 'Ivanov',
        periodFrom: '2026-11-10',
        periodTo: '2026-11-20',
        cvUuid: uuidv4(),
        budget: 1000.00,
        school: 'school',
        courseName: 'course'
    });

    const res = http.post(url, payload, { headers });

    const isOK = check(res,
        { 'status is 201': (r) => r.status === 201 }
    );

    responseTime.add(res.timings.duration);

    if (isOK) {
        successCount.add(1);
    } else {
        failCount.add(1);
        console.error(`[FAIL] ${res.status} - ${res.body}`);
    }
}