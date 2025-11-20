import{j as t,bY as o,C as s}from"./index-Car17Gcm.js";import{M as e}from"./markdown-cb7Z-pD4.js";import{C as a,a as r}from"./component-layout-Dteuvjx3.js";import"./styles-klqT_Tq3.js";import"./html-to-markdown-AEhmV38m.js";import"./image-DlJbul2q.js";import"./index-U7_4jWCn.js";import"./debounce-D0Dr7phT.js";import"./orderBy-BP_idRMj.js";import"./Autocomplete-DCMGQUXT.js";import"./TextField-BsQO6kwp.js";import"./Chip-BUG3txtY.js";import"./Card-hUbZU6Ax.js";import"./CardHeader-Dq_K3cy4.js";import"./CardContent-pV6p1-vC.js";const i=o.image.cover(18),n=`
<h1>h1</h1>
<h2>h2</h2>
<p> <strong>Paragraph</strong> Lorem ipsum is placeholder text commonly used in the graphic, print, and publishing industries for previewing layouts and visual mockups</p>
<p>
  <a href='https://www.google.com/'>Link (https://www.google.com/)</a>
</p>

<h6>List</h6>
<ul>
  <li>
    <input type="checkbox" disabled="" checked=""> Write the press release
  </li>
  <li>
    <input type="checkbox" disabled=""> Update the website
  </li>
  <li>
    <input type="checkbox" disabled=""> Contact the media
  </li>
</ul>

<hr/>

<h6>A table:</h6>

<table>
  <thead>
    <tr>
      <th style="text-align: left;">Syntax</th>
      <th style="text-align: center;">Description</th>
      <th style="text-align: right;">Notes</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="text-align: left;">Header</td>
      <td style="text-align: center;">Title</td>
      <td style="text-align: right;">Here's this</td>
    </tr>
    <tr>
      <td style="text-align: left;">Paragraph</td>
      <td style="text-align: center;">Text</td>
      <td style="text-align: right;">And more</td>
    </tr>
  </tbody>
</table>

<pre><code class="language-javascript">for (var i=1; i &#x3C;= 20; i++) {
  if (i % 15 == 0)
    return "FizzBuzz"
  else if (i % 3 == 0)
    return "Fizz"
  else if (i % 5 == 0)
    return "Buzz"
  else
    return i
  }</code></pre>

<code>Code inline</code>

<p><img alt='cover' src=${i}></p>

<blockquote> <p>A block quote with <s>strikethrough</s> and a URL: <a href='https://reactjs.org'>https://reactjs.org</a>.</p> </blockquote>
`,l=`
# h1

## h2

**Paragraph** Lorem ipsum is placeholder text commonly used in the graphic, print, and publishing industries for previewing layouts and visual mockups.

[Link (https://www.google.com/)](https://www.google.com/)

###### List
- [x] Write the press release
- [ ] Update the website
- [ ] Contact the media

---

###### A table:

| Syntax        | Description     | Notes         |
| :---          | :----:          | ---:          |
| Header        | Title           | Here's this   |
| Paragraph     | Text            | And more      |

\`\`\`tsx
for (var i=1; i &#x3C;= 20; i++) {
  if (i % 15 == 0)
    return "FizzBuzz"
  else if (i % 3 == 0)
    return "Fizz"
  else if (i % 5 == 0)
    return "Buzz"
  else
    return i
  }
\`\`\`

\`Code inline\`

![cover](${i})

> A block quote with ~~strikethrough~~ and a URL: [https://reactjs.org](https://reactjs.org).
`;function p(){return t.jsxs(a,{heroProps:{heading:"Markdown",moreLinks:["https://www.npmjs.com/package/react-markdown"]},containerProps:{maxWidth:"lg",sx:{rowGap:5,columnGap:3,display:"grid",gridTemplateColumns:{xs:"repeat(1, 1fr)",md:"repeat(2, 1fr)"}}},children:[t.jsx(r,{title:"Html content",sx:{py:0},children:t.jsx(e,{children:n})}),t.jsx(r,{title:"Mardown content",sx:{py:0},children:t.jsx(e,{children:l})})]})}const h={title:`Markdown | Components - ${s.appName}`};function L(){return t.jsxs(t.Fragment,{children:[t.jsx("title",{children:h.title}),t.jsx(p,{})]})}export{L as default};
