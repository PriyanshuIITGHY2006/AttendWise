import { useState } from 'react'
import { dayFmt } from '../../domain'
import { useStore } from '../../data/store'
import type { SemesterRow } from '../../data/rows'
import { Dot, Toggle } from '../common'
import { CourseEditor } from './CourseEditor'

export function SemesterDetails({ semester }: { semester: SemesterRow | null }) {
  if (!semester) return <p>Connect and refresh to load the institute semester.</p>
  return <div>
    <strong>{semester.name}</strong>
    <p>Classes: {semester.start_date} – {semester.end_date}</p>
    {semester.mid_sem_start && semester.mid_sem_end && <p>Mid-semester exams: {semester.mid_sem_start} – {semester.mid_sem_end}</p>}
    <p className="muted">Semester dates are set by the institute.</p>
  </div>
}

export function Onboarding() {
  const s = useStore()
  const data = s.derived.data
  const [step, setStep] = useState(0)
  const [adding, setAdding] = useState(false)
  const [name, setName] = useState(data.profile?.full_name ?? '')
  const [firstYear, setFirstYear] = useState(data.isFirstYearUg)

  return (
    <div className="center" style={{ alignItems: 'start' }}>
      <div className="setup">
        <div className="steps">{[0, 1, 2].map((i) => <i key={i} className={i <= step ? 'on' : ''} />)}</div>
        {step === 0 && (
          <>
            <div><div className="caption">Step 1 of 3</div><h1 className="h1">About you</h1></div>
            <label className="field"><span>Your name</span><input className="input" value={name} maxLength={120} onChange={(e) => setName(e.target.value)} /></label>
            <Toggle title="First-year UG" subtitle="Follow the day swaps that apply only to first-year students." checked={firstYear} onChange={setFirstYear} />
            <button className="btn block" style={{ minHeight: 52 }} onClick={() => { s.saveProfile({ fullName: name, firstYear }); setStep(1) }}>Next</button>
          </>
        )}
        {step === 1 && (
          <>
            <div><div className="caption">Step 2 of 3</div><h1 className="h1">Your semester</h1></div>
            <SemesterDetails semester={data.semesterRow} />
            {data.semesterRow
              ? <button className="btn block" onClick={() => setStep(2)}>Next</button>
              : <button className="btn" onClick={() => void s.reload()}>Refresh</button>}
          </>
        )}
        {step >= 2 && (
          <>
            <div><div className="caption">Step 3 of 3</div><h1 className="h1">{adding ? 'Add a course' : 'Your courses'}</h1></div>
            {!data.semesterRow ? (
              <button className="btn" onClick={() => setStep(1)}>View semester</button>
            ) : adding ? (
              <CourseEditor courseId={null} onDone={() => setAdding(false)} onCancel={() => setAdding(false)} />
            ) : (
              <>
                <div className="row wrap" style={{ gap: 6 }}>
                  {data.courses.map((c) => <span key={c.id} className="chip neutral" style={{ padding: '6px 12px', fontSize: 13 }}><Dot color={c.color} />{c.code}</span>)}
                </div>
                <p className="muted">{data.courses.length === 0 ? 'Add each course with its weekly class times. You can change everything later.' : 'Add every course you attend. You can edit timetables any time.'}</p>
                <button className="btn outline block" style={{ minHeight: 52 }} onClick={() => setAdding(true)}>Add a course</button>
                <button className="btn block" style={{ minHeight: 52 }} disabled={data.courses.length === 0} onClick={() => s.finishOnboarding()}>Finish setup</button>
                <button className="btn outline block" onClick={() => setStep(1)}>View semester dates</button>
              </>
            )}
          </>
        )}
      </div>
    </div>
  )
}

export { dayFmt }
